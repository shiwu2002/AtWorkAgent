package com.at_work.agent.service;



import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.at_work.agent.Request.FileUploadResponse;
import com.at_work.agent.Request.FileUploadResponse.FailedFileInfo;
import com.at_work.agent.Request.FileUploadResponse.UploadedFileInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
public class OssService {

    private final OSS ossClient;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;
    
    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    public OssService(OSS ossClient) {
        this.ossClient = ossClient;
    }

    /**
     * 上传文件到阿里云OSS
     * @param file 要上传的文件
     * @return 文件的访问URL
     */
    public String uploadFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("上传的文件不能为空");
        }
        
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        } else if (originalFilename != null && !originalFilename.contains(".")) {
            // 如果没有扩展名，可以根据内容类型推断
            String contentType = file.getContentType();
            if (contentType != null) {
                if (contentType.startsWith("image/")) {
                    ext = getImageExtension(contentType);
                }
            }
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

        // 设置文件元数据
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(file.getSize());
        metadata.setContentType(file.getContentType());

        // 上传文件
        InputStream inputStream = file.getInputStream();
        ossClient.putObject(bucketName, fileName, inputStream, metadata);
        
        // 生成预签名URL，有效期为1小时
        Date expiration = new Date(System.currentTimeMillis() + 3600L * 1000); // 1小时
        java.net.URL signedUrl = ossClient.generatePresignedUrl(bucketName, fileName, expiration);
        
        return signedUrl.toString();
    }
    
    /**
     * 批量上传文件到阿里云OSS
     * @param files 要上传的文件列表
     * @return 上传结果
     */
    public FileUploadResponse uploadFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return new FileUploadResponse(false, "上传的文件列表不能为空");
        }
        
        List<UploadedFileInfo> uploadedFiles = new ArrayList<>();
        List<FailedFileInfo> failedFiles = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                // 验证文件类型
                String contentType = file.getContentType();
                if (!isValidFileType(contentType, file.getOriginalFilename())) {
                    failedFiles.add(new FailedFileInfo(
                        file.getOriginalFilename(), 
                        "不支持的文件类型: " + contentType
                    ));
                    continue;
                }
                
                // 验证文件大小（限制为50MB）
                long maxSize = 50 * 1024 * 1024; // 50MB
                if (file.getSize() > maxSize) {
                    failedFiles.add(new FailedFileInfo(
                        file.getOriginalFilename(), 
                        "文件大小超过限制(50MB)"
                    ));
                    continue;
                }
                
                // 上传文件
                String url = uploadFile(file);
                
                uploadedFiles.add(new UploadedFileInfo(
                    file.getOriginalFilename(),
                    url,
                    file.getSize(),
                    contentType
                ));
                
            } catch (Exception e) {
                failedFiles.add(new FailedFileInfo(
                    file.getOriginalFilename(), 
                    "上传失败: " + e.getMessage()
                ));
            }
        }
        
        // 构建响应
        boolean success = !uploadedFiles.isEmpty();
        String message;
        if (uploadedFiles.isEmpty()) {
            message = "所有文件上传失败";
        } else if (failedFiles.isEmpty()) {
            message = "所有文件上传成功";
        } else {
            message = String.format("部分文件上传成功，成功: %d, 失败: %d", 
                uploadedFiles.size(), failedFiles.size());
        }
        
        return new FileUploadResponse(success, message, uploadedFiles, failedFiles);
    }
    
    /**
     * 验证文件类型是否支持
     * 支持的文件类型：PDF、Word、Excel
     */
    private boolean isValidFileType(String contentType, String filename) {
        if (contentType == null && filename == null) {
            return false;
        }
        
        // 支持的MIME类型
        Set<String> validContentTypes = new HashSet<>(Arrays.asList(
            // PDF
            "application/pdf",
            // Word
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            // Excel
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        ));
        
        // 检查Content-Type
        if (contentType != null && validContentTypes.contains(contentType)) {
            return true;
        }
        
        // 检查文件扩展名
        if (filename != null) {
            String lowerFilename = filename.toLowerCase();
            return lowerFilename.endsWith(".pdf") ||
                   lowerFilename.endsWith(".doc") ||
                   lowerFilename.endsWith(".docx") ||
                   lowerFilename.endsWith(".xls") ||
                   lowerFilename.endsWith(".xlsx");
        }
        
        return false;
    }
    
    /**
     * 从InputStream上传图片到阿里云OSS
     * @param inputStream 图片输入流
     * @param fileName 文件名
     * @return 文件的访问URL
     */
    public String uploadImageFromStream(InputStream inputStream, String fileName) throws IOException {
        if (inputStream == null) {
            throw new IOException("输入流不能为空");
        }
        
        // 设置文件元数据
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType("image/png");

        // 上传文件
        ossClient.putObject(bucketName, fileName, inputStream, metadata);

        // 生成预签名URL，有效期为1小时
        Date expiration = new Date(System.currentTimeMillis() + 3600L * 1000); // 1小时
        java.net.URL signedUrl = ossClient.generatePresignedUrl(bucketName, fileName, expiration);
        
        return signedUrl.toString();
    }
    
    private String getImageExtension(String contentType) {
        switch (contentType) {
            case "image/jpeg":
                return ".jpg";
            case "image/png":
                return ".png";
            case "image/gif":
                return ".gif";
            case "image/webp":
                return ".webp";
            case "image/bmp":
                return ".bmp";
            default:
                return ""; // 未知类型返回空扩展名
        }
    }
    
    private String extractDomainFromEndpoint(String endpoint) {
        if (endpoint.startsWith("https://")) {
            return endpoint.substring(8); // 去掉 https://
        } else if (endpoint.startsWith("http://")) {
            return endpoint.substring(7); // 去掉 http://
        }
        return endpoint;
    }
}
