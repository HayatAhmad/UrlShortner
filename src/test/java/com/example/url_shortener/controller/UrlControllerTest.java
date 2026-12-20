package com.example.url_shortener.controller;

import com.example.url_shortener.dto.CreateShortUrlRequest;
import com.example.url_shortener.dto.CreateShortUrlResponse;
import com.example.url_shortener.service.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UrlController.class)
public class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UrlService urlService;

    @Test
    void shouldCreateShortUrl() throws Exception {
        CreateShortUrlResponse response = new CreateShortUrlResponse(
                1000L,
                "00000g8",
                "http://localhost:8081/00000g8",
                "https://www.google.com",
                Instant.now(),
                null,
                true
        );

        when(urlService.createShortUrl(any(CreateShortUrlRequest.class))).thenReturn(response);

        mockMvc.perform(
                post("/api/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "originalUrl": "https://www.google.com"
                                }
                                """)
        ).andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "http://localhost:8081/00000g8"
                )).andExpect(
                        jsonPath("$.shortCode").value("00000g8")
                ).andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldRejectEmptyUrl() throws Exception {

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "originalUrl": ""
                            }
                            """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.originalUrl")
                        .value("Original Url is required"));

        verifyNoInteractions(urlService);
    }

    @Test
    void shouldRejectPastExpiration() throws Exception {

        mockMvc.perform(
                        post("/api/urls")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "originalUrl": "https://google.com",
                                "expiresAt": "2000-01-01T00:00:00Z"
                            }
                            """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.expiresAt")
                        .value("Expiration must be in the future"));

        verifyNoInteractions(urlService);
    }

}
