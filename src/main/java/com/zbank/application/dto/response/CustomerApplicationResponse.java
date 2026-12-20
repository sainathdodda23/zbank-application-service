package com.zbank.application.dto.response;

public record CustomerApplicationResponse(
        Long applicationId,
        String status,
        String message
) {
}
