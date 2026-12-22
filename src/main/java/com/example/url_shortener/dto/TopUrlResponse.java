package com.example.url_shortener.dto;

public record TopUrlResponse(
        String shortCode,
        long totalClicks
) {
}
