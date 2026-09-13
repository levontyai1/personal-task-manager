package com.levon.personaltaskmanager.exception;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiErrorResponse(
        int status,
        String message,
        OffsetDateTime timestamp,
        Map<String, String> errors
) {
    ApiErrorResponse(int status, String message) {
        this(status, message, OffsetDateTime.now(), null);
    }
    ApiErrorResponse(int status, String message, Map<String, String> errors) {
        this(status, message, OffsetDateTime.now(), errors);
    }
}
