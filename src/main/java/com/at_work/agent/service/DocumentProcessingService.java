package com.at_work.agent.service;

import com.at_work.agent.dto.DocumentParseResult;
import com.at_work.agent.dto.DocumentProcessingResult;
import com.at_work.agent.dto.SemanticAnalysisResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentProcessingService {

    @Autowired
    private DocumentParserService parserService;
    
    @Autowired
    private DocumentSemanticService semanticService;

    public DocumentProcessingResult processDocument(MultipartFile file) {
        DocumentProcessingResult result = new DocumentProcessingResult();
        result.setFileName(file.getOriginalFilename());
        
        try {
            DocumentParseResult parseResult = parserService.parseDocument(file);
            result.setParseResult(parseResult);
            
            if (!parseResult.getSuccess()) {
                result.setSuccess(false);
                result.setErrorMessage("文档解析失败: " + parseResult.getErrorMessage());
                return result;
            }
            
            String extractedText = parseResult.getExtractedText();
            SemanticAnalysisResult semanticResult = semanticService.analyzeDocument(
                extractedText, 
                file.getOriginalFilename()
            );
            result.setSemanticResult(semanticResult);
            
            if (!semanticResult.getSuccess()) {
                result.setSuccess(false);
                result.setErrorMessage("语义分析失败: " + semanticResult.getErrorMessage());
                return result;
            }
            
            result.setSuccess(true);
            result.setMessage("文档处理成功");
            
        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage("文档处理异常: " + e.getMessage());
        }
        
        return result;
    }
}
