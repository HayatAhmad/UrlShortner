package com.example.url_shortener.service;


import com.example.url_shortener.config.UrlProperties;
import com.example.url_shortener.dto.CreateShortUrlRequest;
import com.example.url_shortener.entity.ShortUrl;
import com.example.url_shortener.exception.InvalidUrlException;
import com.example.url_shortener.repository.ShortUrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UrlServiceTest {

    @Mock
    private ShortUrlRepository repository;

    private UrlService service;

    @BeforeEach
    void setup(){

        UrlProperties properties = new UrlProperties(
                "http://localhost:8081",
                7,
                Duration.ofHours(24)
        );

        service = new UrlService(repository, properties);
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
}
