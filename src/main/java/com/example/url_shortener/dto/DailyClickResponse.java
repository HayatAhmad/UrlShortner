package com.example.url_shortener.dto;

import java.time.LocalDate;

public record DailyClickResponse(
        LocalDate localDate,
        long clickCount
) {
}
