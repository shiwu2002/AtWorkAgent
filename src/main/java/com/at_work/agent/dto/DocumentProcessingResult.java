package com.at_work.agent.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文档处理结果DTO（整合解析和语义分析结果）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentProcessingResult {
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文档解析结果
     */
    private DocumentParseResult parseResult;
    
    /**
     * 语义分析结果
     */
    private SemanticAnalysisResult semanticResult;
    
    /**
     * 整体处理是否成功
     */
    private Boolean success;
    
    /**
     * 成功消息
     */
    private String message;
    
    /**
     * 错误信息（如果处理失败）
     */
    private String errorMessage;
}
