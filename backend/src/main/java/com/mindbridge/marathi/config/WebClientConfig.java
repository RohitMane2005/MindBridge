package com.mindbridge.marathi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${whatsapp.api-base-url}")
    private String whatsappApiBaseUrl;

    @Value("${whatsapp.access-token}")
    private String whatsappAccessToken;

    @Value("${ai-service.base-url}")
    private String aiServiceBaseUrl;

    /**
     * WebClient for WhatsApp Cloud API calls.
     */
    @Bean("whatsappWebClient")
    public WebClient whatsappWebClient() {
        return WebClient.builder()
                .baseUrl(whatsappApiBaseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + whatsappAccessToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * WebClient for FastAPI AI service calls.
     * Increased buffer size for audio data transfer.
     */
    @Bean("aiServiceWebClient")
    public WebClient aiServiceWebClient() {
        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(16 * 1024 * 1024)) // 16MB for audio
                .build();

        return WebClient.builder()
                .baseUrl(aiServiceBaseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .exchangeStrategies(strategies)
                .build();
    }
}
