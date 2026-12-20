package com.example.url_shortener.dto;

import java.time.Instant;

public record ShortUrlResponse(
        String originalUrl,
        Instant expiresAt,
        boolean isActive
) {
}
