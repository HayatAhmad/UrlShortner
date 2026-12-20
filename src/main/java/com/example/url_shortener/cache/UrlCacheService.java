package com.example.url_shortener.cache;

import com.example.url_shortener.config.UrlProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UrlCacheService {

    private static final String KEY_PREFIX = "url-shortener:url:";

    private final StringRedisTemplate redisTemplate;

    private final ObjectMapper objectMapper;

    private final UrlProperties properties;

    public Optional<CachedShortUrl> get(String shortCode){

        String key = buildKey(shortCode);

        try {
            String value = redisTemplate.opsForValue().get(key);

            if (value == null) {
                log.info("Cache MISS: {}", shortCode);

                return Optional.empty();
            }

            CachedShortUrl cachedShortUrl = objectMapper.readValue(value, CachedShortUrl.class);

            if (cachedShortUrl == null) {
                return Optional.empty();
            }

            log.info("Cache HIT: {}", shortCode);

            return Optional.of(cachedShortUrl);
        } catch (DataAccessException exception) {

            log.warn(
                    "Failed to retrieve URL cache: {}",
                    shortCode,
                    exception
            );

            return Optional.empty();
        }
    }

    public void put(
            String shortCode,
            CachedShortUrl cachedUrl
    ) {

        if (!cachedUrl.isRedirectable()) {
            return;
        }

        Duration ttl = calculateTtl(
                cachedUrl.expiresAt()
        );

        if (ttl.isNegative() || ttl.isZero()) {
            return;
        }

        try {

            String value = objectMapper
                    .writeValueAsString(cachedUrl);

            redisTemplate.opsForValue().set(
                    buildKey(shortCode),
                    value,
                    ttl
            );

            log.debug(
                    "Cache populated: {}, TTL: {}",
                    shortCode,
                    ttl
            );

        } catch (DataAccessException exception) {

            log.warn(
                    "Failed to populate URL cache: {}",
                    shortCode,
                    exception
            );
        }
    }

    public void evict(String shortCode) {

        try {

            redisTemplate.delete(buildKey(shortCode));

        } catch (DataAccessException exception) {

            log.warn(
                    "Failed to evict URL cache: {}",
                    shortCode,
                    exception
            );
        }
    }

    private Duration calculateTtl(Instant expiresAt) {

        Duration defaultTtl = properties.cacheTtl();

        if (expiresAt == null) {
            return defaultTtl;
        }

        Duration remainingLifetime =
                Duration.between(
                        Instant.now(),
                        expiresAt
                );

        return remainingLifetime.compareTo(defaultTtl) < 0
                ? remainingLifetime
                : defaultTtl;
    }


    private String buildKey(String shortCode){
        return KEY_PREFIX + shortCode;
    }
}
