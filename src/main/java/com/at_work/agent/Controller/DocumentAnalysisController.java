package com.at_work.agent.Controller;

import com.at_work.agent.dto.DocumentProcessingResult;
import com.at_work.agent.service.DocumentProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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

    /**
     * 分析上传的文档
     * 执行两步处理：1.内容解析 2.语义理解
     */
    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeDocument(@RequestParam("file") MultipartFile file) {
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("文件不能为空"));
            }

            // 验证文件格式
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !isSupportedFormat(originalFilename)) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("不支持的文件格式。支持的格式：TXT, PDF, DOC, DOCX"));
            }

            // 执行文档处理（解析 + 语义分析）
            DocumentProcessingResult result = documentProcessingService.processDocument(file);

            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文档分析完成");
            response.put("fileName", originalFilename);
            response.put("fileSize", file.getSize());
            response.put("parseResult", buildParseResult(result));
            response.put("semanticResult", buildSemanticResult(result));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("文档分析失败: " + e.getMessage()));
        }
    }

    /**
     * 分析已上传到OSS的文档（通过URL）
     */
    @PostMapping("/analyze-url")
    public ResponseEntity<?> analyzeDocumentByUrl(@RequestParam("url") String fileUrl) {
        try {
            if (fileUrl == null || fileUrl.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("文件URL不能为空"));
            }

            // TODO: 从OSS下载文件并分析
            // 这需要在OssService中添加下载功能

            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                    .body(createErrorResponse("此功能尚未实现，请使用文件上传方式"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("文档分析失败: " + e.getMessage()));
        }
    }

    /**
     * 健康检查端点
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Document Analysis Service");
        response.put("supportedFormats", new String[]{"TXT", "PDF", "DOC", "DOCX"});
        return ResponseEntity.ok(response);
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

    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}
