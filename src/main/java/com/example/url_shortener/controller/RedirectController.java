package com.example.url_shortener.controller;

import com.example.url_shortener.dto.ShortUrlResponse;
import com.example.url_shortener.event.UrlClickEvent;
import com.example.url_shortener.producer.UrlClickProducer;
import com.example.url_shortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final UrlService urlService;
    private final UrlClickProducer producer;

    @GetMapping("/{shortCode:[a-zA-Z0-9-]{1,32}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode, HttpServletRequest request){
        ShortUrlResponse response = urlService.getOriginalUrl(shortCode);

        if("GET".equals(request.getMethod())){
            UrlClickEvent urlClickEvent = new UrlClickEvent(
                    UUID.randomUUID(),
                    shortCode,
                    Instant.now()
            );

            producer.publish(urlClickEvent);
        }

        // redirect browser
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(response.originalUrl()))
                .cacheControl(CacheControl.noStore())
                .build();
    }
}
