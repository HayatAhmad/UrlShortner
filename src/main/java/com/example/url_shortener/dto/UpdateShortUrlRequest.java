package com.example.url_shortener.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UpdateShortUrlRequest(

        @Size(min =1, max = 4096)
        String originalUrl,

        @Future(message = "Expiration must be in the future")
        Instant expiresAt,

        Boolean clearExpiration
) {

    public UpdateShortUrlRequest {
        if(clearExpiration == null){
            clearExpiration = false;
        }
    }
}
