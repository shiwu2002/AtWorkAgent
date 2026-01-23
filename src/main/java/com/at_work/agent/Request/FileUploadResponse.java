package com.at_work.agent.Request;

import java.util.List;

/**
 * 文件上传响应模型
 */
public class FileUploadResponse {
    
    /**
     * 是否成功
     */
    private boolean success;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 上传成功的文件列表
     */
    private List<UploadedFileInfo> files;
    
    /**
     * 上传失败的文件列表
     */
    private List<FailedFileInfo> failedFiles;

    public FileUploadResponse() {
    }

    public FileUploadResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public FileUploadResponse(boolean success, String message, List<UploadedFileInfo> files, List<FailedFileInfo> failedFiles) {
        this.success = success;
        this.message = message;
        this.files = files;
        this.failedFiles = failedFiles;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<UploadedFileInfo> getFiles() {
        return files;
    }

    public void setFiles(List<UploadedFileInfo> files) {
        this.files = files;
    }

    public List<FailedFileInfo> getFailedFiles() {
        return failedFiles;
    }

    public void setFailedFiles(List<FailedFileInfo> failedFiles) {
        this.failedFiles = failedFiles;
    }

    /**
     * 上传成功的文件信息
     */
    public static class UploadedFileInfo {
        private String originalName;
        private String url;
        private long size;
        private String contentType;

        public UploadedFileInfo() {
        }

        public UploadedFileInfo(String originalName, String url, long size, String contentType) {
            this.originalName = originalName;
            this.url = url;
            this.size = size;
            this.contentType = contentType;
        }

        public String getOriginalName() {
            return originalName;
        }

        public void setOriginalName(String originalName) {
            this.originalName = originalName;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public long getSize() {
            return size;
        }

        public void setSize(long size) {
            this.size = size;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }
    }

    /**
     * 上传失败的文件信息
     */
    public static class FailedFileInfo {
        private String originalName;
        private String reason;

        public FailedFileInfo() {
        }

        public FailedFileInfo(String originalName, String reason) {
            this.originalName = originalName;
            this.reason = reason;
        }

        public String getOriginalName() {
            return originalName;
        }

        public void setOriginalName(String originalName) {
            this.originalName = originalName;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
