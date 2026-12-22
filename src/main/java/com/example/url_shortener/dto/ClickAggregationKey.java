package com.example.url_shortener.dto;

import java.time.LocalDate;

public record ClickAggregationKey(
        String shortCode,
        LocalDate clickDate
) {
}
