package com.at_work.agent.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一API响应结构
 * @param <T> 响应数据类型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    
    /**
     * HTTP状态码常量
     */
    public static class HttpStatus {
        public static final int OK = 200;
        public static final int CREATED = 201;
        public static final int ACCEPTED = 202;
        public static final int NO_CONTENT = 204;
        public static final int BAD_REQUEST = 400;
        public static final int UNAUTHORIZED = 401;
        public static final int FORBIDDEN = 403;
        public static final int NOT_FOUND = 404;
        public static final int CONFLICT = 409;
        public static final int UNPROCESSABLE_ENTITY = 422;
        public static final int INTERNAL_SERVER_ERROR = 500;
        public static final int BAD_GATEWAY = 502;
        public static final int SERVICE_UNAVAILABLE = 503;
    }
    
    /**
     * 业务错误码枚举
     */
    public enum ErrorCode {
        // 通用错误码
        SUCCESS(200, "操作成功"),
        CREATED(201, "创建成功"),
        UPDATED(200, "更新成功"),
        DELETED(200, "删除成功"),
        
        // 客户端错误
        BAD_REQUEST(400, "请求参数错误"),
        UNAUTHORIZED(401, "未授权访问"),
        FORBIDDEN(403, "禁止访问"),
        NOT_FOUND(404, "资源不存在"),
        CONFLICT(409, "资源冲突"),
        VALIDATION_ERROR(422, "数据验证失败"),
        
        // 服务器错误
        INTERNAL_ERROR(500, "服务器内部错误"),
        SERVICE_UNAVAILABLE(503, "服务暂时不可用"),
        
        // 业务错误码
        FILE_UPLOAD_ERROR(4001, "文件上传失败"),
        FILE_PARSE_ERROR(4002, "文件解析失败"),
        DOCUMENT_ANALYSIS_ERROR(4003, "文档分析失败"),
        SEMANTIC_ANALYSIS_ERROR(4004, "语义分析失败"),
        INVALID_FILE_TYPE(4005, "不支持的文件类型"),
        FILE_TOO_LARGE(4006, "文件大小超过限制"),
        API_CALL_ERROR(5001, "外部API调用失败");
        
        private final int code;
        private final String message;
        
        ErrorCode(int code, String message) {
            this.code = code;
            this.message = message;
        }
        
        public int getCode() {
            return code;
        }
        
        public String getMessage() {
            return message;
        }
    }
    
    /**
     * 响应状态码
     */
    private Integer code;
    
    /**
     * 是否成功
     */
    private Boolean success;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;
    
    /**
     * 时间戳
     */
    @Builder.Default
    private Long timestamp = System.currentTimeMillis();
    
    /**
     * 额外信息（可选，用于调试或传递额外数据）
     */
    private Object extra;
    
    // ==================== 基础成功响应 ====================
    
    /**
     * 创建成功响应（带数据）
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK)
                .success(true)
                .message(ErrorCode.SUCCESS.getMessage())
                .data(data)
                .build();
    }
    
    /**
     * 创建成功响应（带自定义消息和数据）
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK)
                .success(true)
                .message(message)
                .data(data)
                .build();
    }
    
    /**
     * 创建成功响应（仅消息，无数据）
     */
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK)
                .success(true)
                .message(message)
                .build();
    }
    
    /**
     * 创建成功响应（无消息无数据）
     */
    public static <T> ApiResponse<T> success() {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK)
                .success(true)
                .message(ErrorCode.SUCCESS.getMessage())
                .build();
    }
    
    // ==================== 特定场景成功响应 ====================
    
    /**
     * 创建资源成功（201 Created）
     */
    public static <T> ApiResponse<T> created(T data) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.CREATED)
                .success(true)
                .message(ErrorCode.CREATED.getMessage())
                .data(data)
                .build();
    }
    
    /**
     * 创建资源成功（带自定义消息）
     */
    public static <T> ApiResponse<T> created(String message, T data) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.CREATED)
                .success(true)
                .message(message)
                .data(data)
                .build();
    }
    
    /**
     * 更新资源成功
     */
    public static <T> ApiResponse<T> updated(T data) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK)
                .success(true)
                .message(ErrorCode.UPDATED.getMessage())
                .data(data)
                .build();
    }
    
    /**
     * 更新资源成功（带自定义消息）
     */
    public static <T> ApiResponse<T> updated(String message, T data) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK)
                .success(true)
                .message(message)
                .data(data)
                .build();
    }
    
    /**
     * 删除资源成功
     */
    public static <T> ApiResponse<T> deleted() {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK)
                .success(true)
                .message(ErrorCode.DELETED.getMessage())
                .build();
    }
    
    /**
     * 删除资源成功（带自定义消息）
     */
    public static <T> ApiResponse<T> deleted(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.OK)
                .success(true)
                .message(message)
                .build();
    }
    
    /**
     * 请求已接受，异步处理中（202 Accepted）
     */
    public static <T> ApiResponse<T> accepted(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.ACCEPTED)
                .success(true)
                .message(message)
                .build();
    }
    
    /**
     * 请求已接受，异步处理中（带任务ID）
     */
    public static <T> ApiResponse<T> accepted(String message, T taskId) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.ACCEPTED)
                .success(true)
                .message(message)
                .data(taskId)
                .build();
    }
    
    // ==================== 错误响应 ====================
    
    /**
     * 创建失败响应（使用ErrorCode）
     */
    public static <T> ApiResponse<T> error(ErrorCode errorCode) {
        return ApiResponse.<T>builder()
                .code(errorCode.getCode())
                .success(false)
                .message(errorCode.getMessage())
                .build();
    }
    
    /**
     * 创建失败响应（使用ErrorCode + 自定义消息）
     */
    public static <T> ApiResponse<T> error(ErrorCode errorCode, String customMessage) {
        return ApiResponse.<T>builder()
                .code(errorCode.getCode())
                .success(false)
                .message(customMessage)
                .build();
    }
    
    /**
     * 创建失败响应（自定义状态码和消息）
     */
    public static <T> ApiResponse<T> error(Integer code, String message) {
        return ApiResponse.<T>builder()
                .code(code)
                .success(false)
                .message(message)
                .build();
    }
    
    /**
     * 创建失败响应（仅消息，默认400）
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.BAD_REQUEST)
                .success(false)
                .message(message)
                .build();
    }
    
    // ==================== 特定错误响应 ====================
    
    /**
     * 未授权错误（401）
     */
    public static <T> ApiResponse<T> unauthorized(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.UNAUTHORIZED)
                .success(false)
                .message(message)
                .build();
    }
    
    /**
     * 禁止访问错误（403）
     */
    public static <T> ApiResponse<T> forbidden(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.FORBIDDEN)
                .success(false)
                .message(message)
                .build();
    }
    
    /**
     * 资源不存在错误（404）
     */
    public static <T> ApiResponse<T> notFound(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.NOT_FOUND)
                .success(false)
                .message(message)
                .build();
    }
    
    /**
     * 资源冲突错误（409）
     */
    public static <T> ApiResponse<T> conflict(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.CONFLICT)
                .success(false)
                .message(message)
                .build();
    }
    
    /**
     * 数据验证错误（422）
     */
    public static <T> ApiResponse<T> validationError(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.UNPROCESSABLE_ENTITY)
                .success(false)
                .message(message)
                .build();
    }
    
    /**
     * 数据验证错误（带验证详情）
     */
    public static <T> ApiResponse<T> validationError(String message, T validationDetails) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.UNPROCESSABLE_ENTITY)
                .success(false)
                .message(message)
                .data(validationDetails)
                .build();
    }
    
    /**
     * 服务器内部错误（500）
     */
    public static <T> ApiResponse<T> serverError(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.INTERNAL_SERVER_ERROR)
                .success(false)
                .message(message)
                .build();
    }
    
    /**
     * 服务不可用错误（503）
     */
    public static <T> ApiResponse<T> serviceUnavailable(String message) {
        return ApiResponse.<T>builder()
                .code(HttpStatus.SERVICE_UNAVAILABLE)
                .success(false)
                .message(message)
                .build();
    }
    
    // ==================== 链式调用支持 ====================
    
    /**
     * 添加额外信息
     */
    public ApiResponse<T> withExtra(Object extra) {
        this.extra = extra;
        return this;
    }
    
    /**
     * 设置自定义时间戳
     */
    public ApiResponse<T> withTimestamp(Long timestamp) {
        this.timestamp = timestamp;
        return this;
    }
    
    /**
     * 修改消息
     */
    public ApiResponse<T> withMessage(String message) {
        this.message = message;
        return this;
    }
}
