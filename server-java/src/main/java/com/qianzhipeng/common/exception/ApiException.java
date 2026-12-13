package com.qianzhipeng.common.exception;

import org.springframework.http.HttpStatus;

/**
 * 业务异常：携带与原 Node 后端一致的 HTTP 状态码。
 * <p>
 * Controller 捕获业务校验失败后抛出该异常，
 * 由 {@link GlobalExceptionHandler} 统一转换为 {@code {"error": "..."}} 响应。
 */
public class ApiException extends RuntimeException {

    /** 返回给客户端的 HTTP 状态码 */
    private final HttpStatus status;

    /**
     * @param status  HTTP 状态码，例如 400 / 404 / 500
     * @param message 返回给前端的错误信息
     */
    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    /**
     * @return 该异常对应的 HTTP 状态码
     */
    public HttpStatus getStatus() {
        return status;
    }
}
