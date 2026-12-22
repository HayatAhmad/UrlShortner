package com.example.url_shortener.dto;

public record ClickAnalyticsResponse(
        String shortCode,
        long totalClicks
) {
}
