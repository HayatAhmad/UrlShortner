package com.example.url_shortener.event;

import java.time.Instant;
import java.util.UUID;

public record UrlClickEvent(

        UUID eventUuid,

        String shortCode,

        Instant clickedAt
) {
}
