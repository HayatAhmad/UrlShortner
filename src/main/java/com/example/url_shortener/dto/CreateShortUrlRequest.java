package com.example.url_shortener.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
        Instant expiresAt,

        @Size(min=3, max=32)
        @Pattern(
             regexp = "[a-zA-Z0-9]+(?:-[a-zA-Z0-9]+)+",
             message = "Custom code must contain alphanumeric "
                + "characters and at least one hyphen"
        )
        String customCode
) {

        public CreateShortUrlRequest(
                String originalUrl,
                Instant expiresAt
        ){
                this(originalUrl, expiresAt, null);
        }
}
