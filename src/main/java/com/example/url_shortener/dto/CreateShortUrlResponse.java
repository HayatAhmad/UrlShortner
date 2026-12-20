package com.example.url_shortener.dto;

import java.time.Instant;

public record CreateShortUrlResponse(
        Long id,
        String shortCode,
        String shortUrl,
        String originalUrl,
        Instant createdAt,
        Instant updatedAt,
        boolean active
) {
}
