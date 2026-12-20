package com.example.url_shortener.event;

import com.example.url_shortener.cache.UrlCacheService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ShortUrlEventListenerTest {

    @Mock
    private UrlCacheService cacheService;

    @InjectMocks
    private ShortUrlEventListener listener;

    @Test
    void shouldEvictCacheWhenUrlUpdated() {

        ShortUrlUpdatedEvent event =
                new ShortUrlUpdatedEvent("google-search");

        listener.handleShortUrlUpdated(event);

        verify(cacheService)
                .evict("google-search");
    }
}