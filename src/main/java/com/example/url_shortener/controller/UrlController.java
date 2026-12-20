package com.example.url_shortener.controller;

import com.example.url_shortener.dto.CreateShortUrlRequest;
import com.example.url_shortener.dto.CreateShortUrlResponse;
import com.example.url_shortener.dto.ShortUrlResponse;
import com.example.url_shortener.dto.UpdateShortUrlRequest;
import com.example.url_shortener.entity.ShortUrl;
import com.example.url_shortener.service.UrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
public class UrlController {

    private final UrlService service;

    @PostMapping
    public ResponseEntity<CreateShortUrlResponse> createShortUrl(@Valid @RequestBody CreateShortUrlRequest request){
        CreateShortUrlResponse response = service.createShortUrl(request);

        return ResponseEntity
                .created(URI.create(response.shortUrl()))
                .body(response);
    }

    @PatchMapping("/{shortCode}")
    public ResponseEntity<CreateShortUrlResponse> updateShortUrl(@PathVariable String shortCode,
                                                                 @Valid @RequestBody UpdateShortUrlRequest request){
        CreateShortUrlResponse response = service.updateShortUrl(shortCode, request);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{shortCode}/deactivate")
    public ResponseEntity<CreateShortUrlResponse> deactivateShortUrl(@PathVariable String shortCode){
        service.deactivateShortUrl(shortCode);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{shortCode}/activate")
    public ResponseEntity<CreateShortUrlResponse> activateShortUrl(@PathVariable String shortCode){
        service.activateShortUrl(shortCode);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @RequestMapping("/{shortCode}")
    public ResponseEntity<ShortUrlResponse> getShortUrl(@PathVariable String shortCode){
        ShortUrlResponse response =  service.getOriginalUrl(shortCode);

        return ResponseEntity.ok(response);
    }
}
