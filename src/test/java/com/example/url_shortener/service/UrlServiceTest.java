package com.example.url_shortener.service;


import com.example.url_shortener.cache.UrlCacheService;
import com.example.url_shortener.config.UrlProperties;
import com.example.url_shortener.dto.CreateShortUrlRequest;
import com.example.url_shortener.dto.UpdateShortUrlRequest;
import com.example.url_shortener.entity.ShortUrl;
import com.example.url_shortener.event.ShortUrlUpdatedEvent;
import com.example.url_shortener.exception.InvalidUrlException;
import com.example.url_shortener.exception.ShortCodeAlreadyExistsException;
import com.example.url_shortener.exception.ShortUrlUnavailableException;
import com.example.url_shortener.repository.ShortUrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UrlServiceTest {

    @Mock
    private ShortUrlRepository repository;

    private UrlService service;

    @Mock
    private UrlCacheService cacheService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @BeforeEach
    void setup(){

        UrlProperties properties = new UrlProperties(
                "http://localhost:8081",
                7,
                Duration.ofHours(24)
        );

        service = new UrlService(repository, properties, cacheService, eventPublisher);
    }

    @Test
    void shouldCreateShortUrl() {
        //Arrange
        CreateShortUrlRequest request = new CreateShortUrlRequest("https://www.google.com", null);
        when(repository.getNextId()).thenReturn(1000L);

        when(repository.saveAndFlush(any(ShortUrl.class)))
                .thenAnswer(
                        invocation -> {
                            ShortUrl entity = invocation.getArgument(0);
                            entity.prePersist();
                            return entity;
                        }
                );

        //Act
        var response = service.createShortUrl(request);
        // Assert
        assertThat(response.id())
                .isEqualTo(1000L);

        assertThat(response.shortCode())
                .isEqualTo("00000g8");

        assertThat(response.shortUrl())
                .isEqualTo(
                        "http://localhost:8081/00000g8"
                );

        assertThat(response.originalUrl())
                .isEqualTo("https://www.google.com");

        assertThat(response.active()).isTrue();

        assertThat(response.createdAt()).isNotNull();

        verify(repository).getNextId();

        verify(repository).saveAndFlush(any(ShortUrl.class));

    }

    @Test
    void shouldRejectInvalidUrl() {

        // Arrange
        CreateShortUrlRequest request =
                new CreateShortUrlRequest(
                        "invalid-url",
                        null
                );

        // Act & Assert
        assertThatThrownBy(() ->
                service.createShortUrl(request)
        ).isInstanceOf(InvalidUrlException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void shouldCreateCustomShortCode() {
        CreateShortUrlRequest request = new CreateShortUrlRequest(
                "https://www.google.com",
                null,
                "google-search"
        );

        when(repository.getNextId()).thenReturn(1L);
        when(repository.existsByShortCode("google-search")).thenReturn(false);
        when(repository.saveAndFlush(any(ShortUrl.class)))
                .thenAnswer(invocation -> {
                    ShortUrl entity = invocation.getArgument(0);
                    entity.prePersist();

                    return entity;
                });

        var response = service.createShortUrl(request);

        assertThat(response.shortCode()).isEqualTo("google-search");
        assertThat(response.shortUrl()).isEqualTo("http://localhost:8081/google-search");
        assertThat(response.originalUrl()).isEqualTo("https://www.google.com");
    }


    @Test
    void shouldRejectDuplicateCustomCode() {

        CreateShortUrlRequest request =
                new CreateShortUrlRequest(
                        "https://www.google.com",
                        null,
                        "google-search"
                );

        when(repository.getNextId()).thenReturn(1000L);

        when(repository.existsByShortCode("google-search"))
                .thenReturn(true);

        assertThatThrownBy(() ->
                service.createShortUrl(request)
        ).isInstanceOf(ShortCodeAlreadyExistsException.class);

        verify(repository, never())
                .saveAndFlush(any(ShortUrl.class));
    }

    @Test
    void shouldUpdateOriginalUrl() {

        ShortUrl shortUrl = ShortUrl.builder()
                .id(1000L)
                .shortCode("google-search")
                .originalUrl("https://www.google.com")
                .active(true)
                .build();

        when(repository.findByShortCode("google-search"))
                .thenReturn(Optional.of(shortUrl));

        UpdateShortUrlRequest request =
                new UpdateShortUrlRequest(
                        "https://www.bing.com",
                        null,
                        false
                );

        var response = service.updateShortUrl(
                "google-search",
                request
        );

        assertThat(response.originalUrl())
                .isEqualTo("https://www.bing.com");

        verify(eventPublisher).publishEvent(
                new ShortUrlUpdatedEvent("google-search")
        );

        verifyNoInteractions(cacheService);
    }

    @Test
    void shouldDeactivateShortUrl() {

        ShortUrl shortUrl = ShortUrl.builder()
                .id(1000L)
                .shortCode("google-search")
                .originalUrl("https://www.google.com")
                .active(true)
                .build();

        when(repository.findByShortCode("google-search"))
                .thenReturn(Optional.of(shortUrl));

        service.deactivateShortUrl("google-search");

        assertThat(shortUrl.isActive()).isFalse();

        verify(eventPublisher).publishEvent(
                new ShortUrlUpdatedEvent("google-search")
        );
    }

    @Test
    void shouldReactivateShortUrl() {

        ShortUrl shortUrl = ShortUrl.builder()
                .id(1000L)
                .shortCode("google-search")
                .originalUrl("https://www.google.com")
                .active(false)
                .build();

        when(repository.findByShortCode("google-search"))
                .thenReturn(Optional.of(shortUrl));

        service.activateShortUrl("google-search");

        assertThat(shortUrl.isActive()).isTrue();

        verify(eventPublisher).publishEvent(
                new ShortUrlUpdatedEvent("google-search")
        );
    }

    @Test
    void shouldRejectActivationOfExpiredUrl() {

        ShortUrl shortUrl = ShortUrl.builder()
                .id(1000L)
                .shortCode("google-search")
                .active(false)
                .expiresAt(Instant.now().minusSeconds(3600))
                .build();

        when(repository.findByShortCode("google-search"))
                .thenReturn(Optional.of(shortUrl));

        assertThatThrownBy(() ->
                service.activateShortUrl("google-search")
        )
                .isInstanceOf(ShortUrlUnavailableException.class)
                .hasMessage("Cannot activate an expired URL");

        verifyNoInteractions(eventPublisher);
    }
}
