package com.example.url_shortener.service;

import com.example.url_shortener.cache.CachedShortUrl;
import com.example.url_shortener.cache.UrlCacheService;
import com.example.url_shortener.config.UrlProperties;
import com.example.url_shortener.dto.CreateShortUrlRequest;
import com.example.url_shortener.dto.CreateShortUrlResponse;
import com.example.url_shortener.dto.ShortUrlResponse;
import com.example.url_shortener.entity.ShortUrl;
import com.example.url_shortener.exception.ShortUrlNotFoundException;
import com.example.url_shortener.exception.ShortUrlUnavailableException;
import com.example.url_shortener.repository.ShortUrlRepository;
import com.example.url_shortener.util.Base62Encoder;
import com.example.url_shortener.util.UrlValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final ShortUrlRepository repository;
    private final UrlProperties properties;
    private final UrlCacheService cacheService;

    public CreateShortUrlResponse createShortUrl(CreateShortUrlRequest request) {
        UrlValidator.validate(request.originalUrl());

        Long id = repository.getNextId();

        String shortCode = Base62Encoder.encode(id, properties.defaultCodeLength());

        ShortUrl shortUrl = ShortUrl
                .builder()
                .id(id)
                .originalUrl(request.originalUrl())
                .shortCode(shortCode)
                .expiresAt(request.expiresAt())
                .active(true)
                .build();

        ShortUrl saved = repository.saveAndFlush(shortUrl);

        return new CreateShortUrlResponse(
                saved.getId(),
                saved.getShortCode(),
                properties.baseUrl() + "/" + saved.getShortCode(),
                request.originalUrl(),
                saved.getCreatedAt(),
                saved.getUpdatedAt(),
                saved.isActive()
        );
    }

    @Transactional(readOnly = true)
    public ShortUrlResponse getOriginalUrl(String shortCode) {
        //check redis
        Optional<CachedShortUrl> cachedResult = cacheService.get(shortCode);

        if (cachedResult.isPresent()) {
            CachedShortUrl cachedUrl = cachedResult.get();

            validateRedirectable(cachedUrl.active(), cachedUrl.isExpired());

            return new ShortUrlResponse(
                    cachedUrl.originalUrl(),
                    cachedUrl.expiresAt(),
                    true
            );
        }

        ShortUrl shortUrl = repository
                .findByShortCode(shortCode)
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));

        validateRedirectable(shortUrl.isActive(), shortUrl.isExpired());

        CachedShortUrl cachedShortUrl =
                new CachedShortUrl(shortUrl.getOriginalUrl(),
                        shortUrl.getExpiresAt(),
                        shortUrl.isActive());

        cacheService.put(shortCode, cachedShortUrl);

        return new ShortUrlResponse(
                shortUrl.getOriginalUrl(),
                shortUrl.getExpiresAt(),
                shortUrl.isActive()
        );
    }

    private void validateRedirectable(
            boolean active,
            boolean expired
    ) {

        if (!active) {

            throw new ShortUrlUnavailableException(
                    "Short URL has been deactivated"
            );
        }

        if (expired) {

            throw new ShortUrlUnavailableException(
                    "Short URL has expired"
            );
        }
    }

}
