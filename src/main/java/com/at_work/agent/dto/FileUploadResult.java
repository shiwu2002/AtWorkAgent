package com.at_work.agent.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文件上传结果DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResult {
    
    /**
     * 上传成功的文件列表
     */
    private List<UploadedFileInfo> files;
    
    /**
     * 上传失败的文件列表
     */
    private List<FailedFileInfo> failedFiles;

    /**
     * 上传成功的文件信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UploadedFileInfo {
        private String originalName;
        private String url;
        private long size;
        private String contentType;
    }

    /**
     * 上传失败的文件信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FailedFileInfo {
        private String originalName;
        private String reason;
    }
}
