package com.example.url_shortener.controller;

import com.example.url_shortener.dto.CreateShortUrlRequest;
import com.example.url_shortener.dto.CreateShortUrlResponse;
import com.example.url_shortener.dto.ShortUrlResponse;
import com.example.url_shortener.entity.ShortUrl;
import com.example.url_shortener.service.UrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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

    @GetMapping
    @RequestMapping("/{shortCode}")
    public ResponseEntity<ShortUrlResponse> getShortUrl(@PathVariable String shortCode){
        ShortUrlResponse response =  service.getOriginalUrl(shortCode);

        return ResponseEntity.ok(response);
    }
}
