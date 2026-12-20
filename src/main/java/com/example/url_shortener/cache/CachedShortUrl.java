package com.example.url_shortener.cache;

import java.time.Instant;

public record CachedShortUrl(
        String originalUrl,
        Instant expiresAt,
        boolean active
) {

    public boolean isExpired(){
        return expiresAt != null && !expiresAt.isAfter(Instant.now());
    }

    public boolean isRedirectable(){
        return active && !isExpired();
    }
}
