package com.at_work.agent.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 语义分析结果DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SemanticAnalysisResult {
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 关键信息点（3-5个）
     */
    private String keyPoints;
    
    /**
     * 文档摘要（200字左右）
     */
    private String summary;
    
    /**
     * 文档主题和类别
     */
    private String topics;
    
    /**
     * 关键实体和术语
     */
    private String entities;
    
    /**
     * 分析是否成功
     */
    private Boolean success;
    
    /**
     * 错误信息（如果分析失败）
     */
    private String errorMessage;
}
