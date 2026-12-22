package com.mindbridge.marathi.service;

import com.mindbridge.marathi.dto.ai.AIProcessRequest;
import com.mindbridge.marathi.dto.ai.AIProcessResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

/**
 * HTTP client for calling the FastAPI AI service.
 * Handles retries and timeouts.
 */
@Service
@Slf4j
public class AIGatewayService {

    private final WebClient aiWebClient;
    private final int timeoutSeconds;

    public AIGatewayService(
            @Qualifier("aiServiceWebClient") WebClient aiWebClient,
            @Value("${ai-service.timeout-seconds:30}") int timeoutSeconds) {
        this.aiWebClient = aiWebClient;
        this.timeoutSeconds = timeoutSeconds;
    }

    public AIProcessResponse processMessage(AIProcessRequest request) {
        try {
            return aiWebClient
                    .post()
                    .uri("/ai/process")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AIProcessResponse.class)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .retry(1)
                    .block();
        } catch (Exception e) {
            log.error("AI service call failed for userId: {}", request.getUserId(), e);
            return null;
        }
    }

    public boolean isHealthy() {
        try {
            String result = aiWebClient.get().uri("/health")
                    .retrieve().bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(5)).block();
            return result != null;
        } catch (Exception e) {
            return false;
        }
    }
}
