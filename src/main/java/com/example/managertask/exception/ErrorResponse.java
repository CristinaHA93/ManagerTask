package com.example.managertask.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public record ErrorResponse(
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime timestamp,
        int status,
        String message,
        String error,
        String path
) {
    public ErrorResponse(LocalDateTime timestamp, int status, String message, String error) {
        this(timestamp, status, message, error, null);
    }
}
