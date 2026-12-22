package com.mindbridge.marathi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mindbridge.marathi.dto.webhook.WebhookPayload;
import com.mindbridge.marathi.dto.webhook.WhatsAppMessage;
import com.mindbridge.marathi.service.MessageRouterService;
import com.mindbridge.marathi.util.SignatureValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * WhatsApp Cloud API Webhook Controller.
 *
 * GET  /webhook/whatsapp — Webhook verification (called once by Meta during setup)
 * POST /webhook/whatsapp — Incoming message/event handler
 */
@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
@Slf4j
public class WhatsAppWebhookController {

    private final SignatureValidator signatureValidator;
    private final MessageRouterService messageRouterService;
    private final ObjectMapper objectMapper;

    @Value("${whatsapp.verify-token}")
    private String verifyToken;

    /**
     * Webhook verification endpoint.
     * Meta sends a GET request with hub.mode, hub.challenge, and hub.verify_token.
     * We must return the challenge string to confirm the webhook.
     */
    @GetMapping("/whatsapp")
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.challenge") String challenge,
            @RequestParam("hub.verify_token") String token) {

        log.info("Webhook verification request: mode={}, token={}", mode, token);

        if ("subscribe".equals(mode) && verifyToken.equals(token)) {
            log.info("Webhook verified successfully");
            return ResponseEntity.ok(challenge);
        }

        log.warn("Webhook verification failed: token mismatch");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    /**
     * Incoming webhook event handler.
     * Returns 200 OK immediately — actual processing is async.
     * WhatsApp retries if we don't respond within 10 seconds.
     */
    @PostMapping("/whatsapp")
    public ResponseEntity<Void> handleWebhook(
            @RequestBody String rawPayload,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature) {

        // Step 1: Validate signature
        if (!signatureValidator.isValid(rawPayload, signature)) {
            log.warn("Invalid webhook signature — rejecting payload");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Step 2: Parse and route asynchronously
        try {
            WebhookPayload payload = objectMapper.readValue(rawPayload, WebhookPayload.class);

            if (payload.getEntry() != null) {
                for (WebhookPayload.Entry entry : payload.getEntry()) {
                    if (entry.getChanges() != null) {
                        for (WebhookPayload.Change change : entry.getChanges()) {
                            if (change.getValue() != null && change.getValue().getMessages() != null) {
                                List<WhatsAppMessage> messages = change.getValue().getMessages();
                                String contactName = extractContactName(change.getValue());

                                for (WhatsAppMessage message : messages) {
                                    // Async processing — don't block the webhook response
                                    messageRouterService.routeMessageAsync(message, contactName);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error parsing webhook payload", e);
            // Still return 200 — don't make Meta retry on parse errors
        }

        // Step 3: Return 200 OK immediately
        return ResponseEntity.ok().build();
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("MindBridge Marathi is running 🧡");
    }

    private String extractContactName(WebhookPayload.Value value) {
        if (value.getContacts() != null && !value.getContacts().isEmpty()) {
            WebhookPayload.Contact contact = value.getContacts().get(0);
            if (contact.getProfile() != null) {
                return contact.getProfile().getName();
            }
        }
        return null;
    }
}
