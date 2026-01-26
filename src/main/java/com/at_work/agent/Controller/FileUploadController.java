package com.at_work.agent.Controller;

import com.at_work.agent.Common.ApiResponse;
import com.at_work.agent.dto.FileUploadResult;
import com.at_work.agent.service.OssService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件上传控制器
 * 提供文件上传到OSS的功能
 */
@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*")
public class FileUploadController {

    @Autowired
    private OssService ossService;

    /**
     * 批量上传文件
     */
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<FileUploadResult>> uploadFiles(
            @RequestParam("files") List<MultipartFile> files) {
        
        try {
            ApiResponse<FileUploadResult> response = ossService.uploadFiles(files);
            
            if (response.getSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.serverError("上传过程中发生错误: " + e.getMessage()));
        }
    }

    /**
     * 上传单个文件
     */
    @PostMapping("/upload/single")
    public ResponseEntity<ApiResponse<FileUploadResult>> uploadSingleFile(
            @RequestParam("file") MultipartFile file) {
        
        try {
            ApiResponse<FileUploadResult> response = ossService.uploadFiles(List.of(file));
            
            if (response.getSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.serverError("上传过程中发生错误: " + e.getMessage()));
        }
    }

    /**
     * 健康检查端点
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(
                ApiResponse.success("文件上传服务运行正常")
        );
    }
}
