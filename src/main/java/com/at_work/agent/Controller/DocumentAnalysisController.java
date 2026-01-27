package com.at_work.agent.controller;

import com.at_work.agent.common.ApiResponse;
import com.at_work.agent.dto.DocumentParseResult;
import com.at_work.agent.dto.DocumentProcessingResult;
import com.at_work.agent.service.DocumentParserService;
import com.at_work.agent.service.DocumentProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 文档分析控制器
 * 提供文档上传后的内容解析和语义理解功能
 */
@RestController
@RequestMapping("/api/document")
@CrossOrigin(origins = "*")
public class DocumentAnalysisController {

    @Autowired
    private DocumentProcessingService documentProcessingService;


    @Autowired
    private DocumentParserService documentParserService;

    /**
     * 分析上传的文档
     * 执行两步处理：1.内容解析 2.语义理解
     */
    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<Map<String, Object>>> analyzeDocument(
            @RequestParam("file") MultipartFile file) {
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("文件不能为空"));
            }

            // 验证文件格式
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !isSupportedFormat(originalFilename)) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("不支持的文件格式。支持的格式：TXT, PDF, DOC, DOCX"));
            }

            // 执行文档处理（解析 + 语义分析）
            DocumentProcessingResult result = documentProcessingService.processDocument(file);

            // 构建响应数据
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("fileName", originalFilename);
            responseData.put("fileSize", file.getSize());
            responseData.put("parseResult", buildParseResult(result));
            responseData.put("semanticResult", buildSemanticResult(result));

            return ResponseEntity.ok(
                    ApiResponse.success("文档分析完成", responseData)
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.serverError("文档分析失败: " + e.getMessage()));
        }
    }


    /**
     * 简单文档解析接口（可选择是否保留格式）
     * @param file 上传的文件
     */
    @PostMapping("/parse")
    public ApiResponse<Map<String, Object>> parseDocument(
            @RequestParam("file") MultipartFile file) {
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ApiResponse.error("文件不能为空");
            }

            // 验证文件格式
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !isSupportedFormat(originalFilename)) {
                return ApiResponse.error("不支持的文件格式。支持的格式：TXT, PDF, DOC, DOCX");
            }

            // 解析文档（根据plainText参数决定是否移除格式）
            DocumentParseResult document = documentParserService.parseDocument(file);

            Map<String, Object> response = new HashMap<>();
            response.put("fileName", document.getFileName());
            response.put("fileSize", document.getFileSize());
            response.put("contentType", document.getContentType());
            response.put("extractedText", document.getExtractedText());
            response.put("paragraphs", document.getParagraphs());
            response.put("wordCount", document.getWordCount());
            response.put("success", document.getSuccess());

            return ApiResponse.success("文档解析完成", response);

        } catch (Exception e) {
            return ApiResponse.serverError("文档解析失败: " + e.getMessage());
        }
    }

    @PostMapping("/analyze1")
    public ApiResponse<Map<String, Object>> analyzeDocument1(
            @RequestParam("file") MultipartFile file) {
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ApiResponse.error("文件不能为空");
            }

            // 验证文件格式
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !isSupportedFormat(originalFilename)) {
                return ApiResponse.error("不支持的文件格式。支持的格式：TXT, PDF, DOC, DOCX");
            }


            DocumentParseResult document = documentParserService.parseDocument(file, true);

            Map<String, Object> response = new HashMap<>();
            response.put("fileName", document.getFileName());
            response.put("fileSize", document.getFileSize());
            response.put("contentType", document.getContentType());
            response.put("extractedText", document.getExtractedText());
            response.put("paragraphs", document.getParagraphs());
            response.put("wordCount", document.getWordCount());
            response.put("success", document.getSuccess());

            return ApiResponse.success("文档分析完成", response);

        } catch (Exception e) {
            return ApiResponse.serverError("文档分析失败: " + e.getMessage());
        }
    }


    /**
     * 分析已上传到OSS的文档（通过URL）
     */
    @PostMapping("/analyze-url")
    public ResponseEntity<ApiResponse<Object>> analyzeDocumentByUrl(
            @RequestParam("url") String fileUrl) {
        try {
            if (fileUrl == null || fileUrl.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("文件URL不能为空"));
            }

            // TODO: 从OSS下载文件并分析
            // 这需要在OssService中添加下载功能

            return ResponseEntity.status(501)
                    .body(ApiResponse.error(501, "此功能尚未实现，请使用文件上传方式"));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.serverError("文档分析失败: " + e.getMessage()));
        }
    }

    /**
     * 健康检查端点
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("status", "UP");
        healthData.put("service", "Document Analysis Service");
        healthData.put("supportedFormats", new String[]{"TXT", "PDF", "DOC", "DOCX"});
        
        return ResponseEntity.ok(
                ApiResponse.success("服务运行正常", healthData)
        );
    }

    /**
     * 检查文件格式是否支持
     */
    private boolean isSupportedFormat(String filename) {
        String lowerName = filename.toLowerCase();
        return lowerName.endsWith(".txt") ||
               lowerName.endsWith(".pdf") ||
               lowerName.endsWith(".doc") ||
               lowerName.endsWith(".docx");
    }

    /**
     * 构建解析结果响应
     */
    private Map<String, Object> buildParseResult(DocumentProcessingResult result) {
        Map<String, Object> parseResult = new HashMap<>();
        parseResult.put("fileName", result.getParseResult().getFileName());
        parseResult.put("fileSize", result.getParseResult().getFileSize());
        parseResult.put("contentType", result.getParseResult().getContentType());
        parseResult.put("extractedText", result.getParseResult().getExtractedText());
        parseResult.put("paragraphs", result.getParseResult().getParagraphs());
        parseResult.put("wordCount", result.getParseResult().getWordCount());
        parseResult.put("success", result.getParseResult().getSuccess());
        return parseResult;
    }

    /**
     * 构建语义分析结果响应
     */
    private Map<String, Object> buildSemanticResult(DocumentProcessingResult result) {
        Map<String, Object> semanticResult = new HashMap<>();
        semanticResult.put("keyPoints", result.getSemanticResult().getKeyPoints());
        semanticResult.put("summary", result.getSemanticResult().getSummary());
        semanticResult.put("topics", result.getSemanticResult().getTopics());
        semanticResult.put("entities", result.getSemanticResult().getEntities());
        return semanticResult;
    }
}
