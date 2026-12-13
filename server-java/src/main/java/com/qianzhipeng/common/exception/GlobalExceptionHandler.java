package com.qianzhipeng.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * 统一异常处理，保证错误响应格式与 Express 版一致：{@code {"error": "错误信息"}}。
 * <p>
 * 各 Controller 中也会把业务异常包装成 {@link ApiException} 并指定状态码，
 * 最终都由这里输出，避免每个接口手写响应体。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理主动抛出的业务异常，按其携带的状态码返回。
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, String>> handleApiException(ApiException e) {
        return build(e.getStatus(), e.getMessage());
    }

    /**
     * 处理请求体无法解析的情况，例如空 body、JSON 字段类型不匹配。
     * 原 Express 版对这类请求同样返回 400。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException e) {
        return build(HttpStatus.BAD_REQUEST, "请求参数格式错误");
    }

    /**
     * 兜底处理未预期的异常，记录完整堆栈并返回 500。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception e) {
        log.error("Unhandled exception", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    /**
     * 构造统一的错误响应体；message 为 null 时返回空字符串，避免 Map.of 抛空指针。
     */
    private ResponseEntity<Map<String, String>> build(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(Map.of("error", message == null ? "" : message));
    }
}
