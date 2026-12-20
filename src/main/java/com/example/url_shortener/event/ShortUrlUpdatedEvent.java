package com.example.url_shortener.event;

public record ShortUrlUpdatedEvent(
        String shortCode
) {
}
