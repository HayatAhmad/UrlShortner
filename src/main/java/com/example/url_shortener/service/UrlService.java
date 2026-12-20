package com.example.url_shortener.service;

import com.example.url_shortener.cache.CachedShortUrl;
import com.example.url_shortener.cache.UrlCacheService;
import com.example.url_shortener.config.UrlProperties;
import com.example.url_shortener.dto.CreateShortUrlRequest;
import com.example.url_shortener.dto.CreateShortUrlResponse;
import com.example.url_shortener.dto.ShortUrlResponse;
import com.example.url_shortener.dto.UpdateShortUrlRequest;
import com.example.url_shortener.entity.ShortUrl;
import com.example.url_shortener.event.ShortUrlUpdatedEvent;
import com.example.url_shortener.exception.InvalidUrlUpdateException;
import com.example.url_shortener.exception.ShortCodeAlreadyExistsException;
import com.example.url_shortener.exception.ShortUrlNotFoundException;
import com.example.url_shortener.exception.ShortUrlUnavailableException;
import com.example.url_shortener.repository.ShortUrlRepository;
import com.example.url_shortener.util.Base62Encoder;
import com.example.url_shortener.util.UrlValidator;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final ShortUrlRepository repository;
    private final UrlProperties properties;
    private final UrlCacheService cacheService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public CreateShortUrlResponse createShortUrl(CreateShortUrlRequest request) {
        UrlValidator.validate(request.originalUrl());

        Long id = repository.getNextId();

        String shortCode = null;

        if (request.customCode() != null) {
            shortCode = request.customCode();

            if (repository.existsByShortCode(shortCode)) {
                throw new ShortCodeAlreadyExistsException(shortCode);
            }
        } else {
            shortCode = Base62Encoder.encode(id, properties.defaultCodeLength());
        }

        ShortUrl shortUrl = ShortUrl
                .builder()
                .id(id)
                .originalUrl(request.originalUrl())
                .shortCode(shortCode)
                .expiresAt(request.expiresAt())
                .active(true)
                .build();

        try {
            ShortUrl saved = repository.saveAndFlush(shortUrl);
            return toResponse(saved);

        } catch (DataIntegrityViolationException e) {
            if (isShortCodeConflict(e)) {
                throw new ShortCodeAlreadyExistsException(shortCode);
            }

            throw e;
        }
    }

    @Transactional
    public CreateShortUrlResponse getShortUrl(String shortCode){
        return toResponse(findShortUrl(shortCode));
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

    @Transactional
    public CreateShortUrlResponse updateShortUrl(String shortCode, UpdateShortUrlRequest request){

        if(request.clearExpiration() != null && request.expiresAt() != null){
            throw new InvalidUrlUpdateException(
                    "Cannot set and clear expiration at the same time"
            );
        }

        ShortUrl shortUrl = findShortUrl(shortCode);

        if(request.originalUrl() != null){
            UrlValidator.validate(request.originalUrl());
            shortUrl.setOriginalUrl(request.originalUrl());
        }

        if(request.clearExpiration() != null){
            shortUrl.setExpiresAt(null);
        } else if(request.expiresAt() != null){
            shortUrl.setExpiresAt(request.expiresAt());
        }

        repository.flush();

        eventPublisher.publishEvent(new ShortUrlUpdatedEvent(shortCode));

        return toResponse(shortUrl);
    }

    @Transactional
    public void deactivateShortUrl(String shortCode){
        ShortUrl shortUrl = findShortUrl(shortCode);
        shortUrl.setActive(false);
        eventPublisher.publishEvent(new ShortUrlUpdatedEvent(shortCode));
    }

    @Transactional
    public void activateShortUrl(String shortCode){
        ShortUrl shortUrl = findShortUrl(shortCode);

        if(shortUrl.isExpired()){
            throw new ShortUrlUnavailableException("Cannot activate an expired URL");
        }
        shortUrl.setActive(true);
        eventPublisher.publishEvent(new ShortUrlUpdatedEvent(shortCode));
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

    private boolean isShortCodeConflict(Throwable exception) {
        Throwable cause = exception;

        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation) {
                return "uk_short_url_code".equals(violation.getConstraintViolations());
            }

            cause = cause.getCause();
        }

        return false;
    }

    private CreateShortUrlResponse toResponse(ShortUrl shortUrl) {
        return new CreateShortUrlResponse(
                shortUrl.getId(),
                shortUrl.getShortCode(),
                properties.baseUrl() + "/" + shortUrl.getShortCode(),
                shortUrl.getOriginalUrl(),
                shortUrl.getCreatedAt(),
                shortUrl.getUpdatedAt(),
                shortUrl.isActive()
        );
    }

    private ShortUrl findShortUrl(String shortCode) {
        return repository.findByShortCode(shortCode).orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
    }

}
