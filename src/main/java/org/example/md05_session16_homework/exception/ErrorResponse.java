package org.example.md05_session16_homework.exception;

import java.time.Instant;

/** Body trả về cho client khi có lỗi. Không lộ stack trace ra ngoài. */
public record ErrorResponse(Instant timestamp, int status, String error, String message, String path) {
}
