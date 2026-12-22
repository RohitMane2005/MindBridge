package com.mindbridge.marathi.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

@Service
@Slf4j
public class WhatsAppMessageService {

    private final WebClient whatsappWebClient;
    private final String phoneNumberId;

    public WhatsAppMessageService(
            @Qualifier("whatsappWebClient") WebClient whatsappWebClient,
            @Value("${whatsapp.phone-number-id}") String phoneNumberId) {
        this.whatsappWebClient = whatsappWebClient;
        this.phoneNumberId = phoneNumberId;
    }

    public void sendText(String to, String text) {
        Map<String, Object> body = Map.of(
            "messaging_product", "whatsapp", "to", to,
            "type", "text", "text", Map.of("body", text));
        sendMessage(body);
    }

    public void sendInteractiveButtons(String to, String bodyText, String... buttonPairs) {
        List<Map<String, Object>> buttons = new ArrayList<>();
        for (int i = 0; i < buttonPairs.length - 1; i += 2) {
            buttons.add(Map.of("type", "reply", "reply",
                Map.of("id", buttonPairs[i], "title", buttonPairs[i + 1].substring(0, Math.min(buttonPairs[i + 1].length(), 20)))));
        }
        Map<String, Object> interactive = Map.of(
            "type", "button", "body", Map.of("text", bodyText),
            "action", Map.of("buttons", buttons));
        sendMessage(Map.of("messaging_product", "whatsapp", "to", to,
            "type", "interactive", "interactive", interactive));
    }

    public void sendAudio(String to, String audioUrl) {
        sendMessage(Map.of("messaging_product", "whatsapp", "to", to,
            "type", "audio", "audio", Map.of("link", audioUrl)));
    }

    public void markAsRead(String messageId) {
        sendMessage(Map.of("messaging_product", "whatsapp",
            "status", "read", "message_id", messageId));
    }

    public byte[] downloadMedia(String mediaId) {
        try {
            Map response = whatsappWebClient.get().uri("/{id}", mediaId)
                .retrieve().bodyToMono(Map.class).block();
            if (response == null) return null;
            String url = (String) response.get("url");
            return whatsappWebClient.get().uri(url)
                .retrieve().bodyToMono(byte[].class).block();
        } catch (Exception e) {
            log.error("Failed to download media: {}", mediaId, e);
            return null;
        }
    }

    private void sendMessage(Map<String, Object> body) {
        try {
            whatsappWebClient.post().uri("/{id}/messages", phoneNumberId)
                .bodyValue(body).retrieve().bodyToMono(String.class)
                .doOnError(e -> log.error("WhatsApp send failed", e))
                .subscribe();
        } catch (Exception e) {
            log.error("Error sending WhatsApp message", e);
        }
    }
}
