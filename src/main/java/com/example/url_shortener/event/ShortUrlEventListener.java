package com.example.url_shortener.event;

import com.example.url_shortener.cache.UrlCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShortUrlEventListener {

    private final UrlCacheService cacheService;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleShortUrlUpdated(
            ShortUrlUpdatedEvent event
    ){
        log.debug("Invalidating cache for: {}", event.shortCode());
        cacheService.evict(event.shortCode());
    }
}
