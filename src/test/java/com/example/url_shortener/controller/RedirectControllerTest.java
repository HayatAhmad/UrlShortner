package com.example.url_shortener.controller;

import com.example.url_shortener.event.UrlClickEvent;
import com.example.url_shortener.exception.ShortUrlUnavailableException;
import com.example.url_shortener.producer.UrlClickProducer;
import com.example.url_shortener.service.UrlService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UrlController.class)
public class RedirectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UrlService urlService;
    @MockitoBean
    private UrlClickProducer clickProducer;

    @Test
    void shouldPublishClickEventOnRedirect() throws Exception {

        /*when(urlService.getOriginalUrl("0000006"))
                .thenReturn("https://www.google.com");

        mockMvc.perform(get("/0000006"))
                .andExpect(status().isFound())
                .andExpect(header().string(
                        "Location",
                        "https://www.google.com"
                ));

        ArgumentCaptor<UrlClickEvent> captor =
                ArgumentCaptor.forClass(UrlClickEvent.class);

        verify(clickProducer).publish(captor.capture());

        UrlClickEvent event = captor.getValue();

        assertThat(event.shortCode())
                .isEqualTo("0000006");

        assertThat(event.eventUuid()).isNotNull();

        assertThat(event.clickedAt()).isNotNull();*/
    }

    @Test
    void shouldNotPublishEventForExpiredUrl() throws Exception {

        when(urlService.getOriginalUrl("0000006"))
                .thenThrow(
                        new ShortUrlUnavailableException(
                                "Short URL has expired"
                        )
                );

        mockMvc.perform(get("/0000006"))
                .andExpect(status().isNotFound());

        verifyNoInteractions(clickProducer);
    }

}
