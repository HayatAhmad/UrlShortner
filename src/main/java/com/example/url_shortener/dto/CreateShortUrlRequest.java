package com.example.url_shortener.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateShortUrlRequest(

        @NotBlank(message = "Original Url is required")
        @Size(
                max = 4096,
                message = "URL must not exceed 4096 characters"
        )
        String originalUrl,

        @Future(message = "Expiration must be in the future")
        Instant expiresAt
) { }
