package com.example.url_shortener.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.url")
public record UrlProperties (

    @NotBlank
    String baseUrl,

    @Min(1)
    @Max(32)
    int defaultCodeLength,

    @NotNull
    Duration cacheTtl
){}
