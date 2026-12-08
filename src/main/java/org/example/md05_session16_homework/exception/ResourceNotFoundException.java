package org.example.md05_session16_homework.exception;

/** Lỗi nghiệp vụ "không tìm thấy" - là lỗi dự kiến, chỉ cần log WARN, không cần stack trace. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
