package org.example.md05_session16_homework.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

import static net.logstash.logback.argument.StructuredArguments.kv;

/**
 * Bắt exception tập trung cho mọi controller:
 * - Ghi log 1 lần duy nhất tại đây (controller không cần try/catch + log).
 * - Trả về JSON lỗi gọn gàng cho client, không lộ stack trace.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Lỗi nghiệp vụ dự kiến -> WARN, không kèm exception nên không sinh stack_trace. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("Resource not found: {}",
                ex.getMessage(),
                kv("http_method", req.getMethod()),
                kv("path", req.getRequestURI()),
                kv("status", 404));
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    /** Lỗi không lường trước -> ERROR, truyền ex làm tham số cuối để LogstashEncoder đưa vào field stack_trace. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest req) {
        log.error("Unhandled exception: {}",
                ex.getMessage(),
                kv("http_method", req.getMethod()),
                kv("path", req.getRequestURI()),
                kv("status", 500),
                ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", req);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest req) {
        ErrorResponse body = new ErrorResponse(Instant.now(), status.value(),
                status.getReasonPhrase(), message, req.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
