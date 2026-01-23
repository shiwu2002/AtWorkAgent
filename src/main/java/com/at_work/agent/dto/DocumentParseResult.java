package com.at_work.agent.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文档解析结果DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentParseResult {
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 内容类型
     */
    private String contentType;
    
    /**
     * 提取的文本内容
     */
    private String extractedText;
    
    /**
     * 段落列表
     */
    private List<String> paragraphs;
    
    /**
     * 字数统计
     */
    private Integer wordCount;
    
    /**
     * 解析是否成功
     */
    private Boolean success;
    
    /**
     * 错误信息（如果解析失败）
     */
    private String errorMessage;
}
