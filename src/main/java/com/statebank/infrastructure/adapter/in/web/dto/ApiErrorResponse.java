package com.statebank.infrastructure.adapter.in.web.dto;

import java.time.Instant;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String errorCode,
        String message,
        String path
) {
}
