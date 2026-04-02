package com.zorvyn.project.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String message,
        String path,
        Map<String, String> errors
) {
    public ErrorResponse(LocalDateTime timestamp, int status, String message, String path) {
        this(timestamp, status, message, path, null);
    }
}
