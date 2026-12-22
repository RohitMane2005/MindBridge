package com.mindbridge.marathi.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * Validates X-Hub-Signature-256 header from WhatsApp Cloud API webhooks.
 * Ensures incoming webhooks are genuinely from Meta.
 */
@Component
@Slf4j
public class SignatureValidator {

    @Value("${whatsapp.app-secret:}")
    private String appSecret;

    /**
     * Validates the webhook payload signature.
     *
     * @param payload   Raw request body as string
     * @param signature Value of X-Hub-Signature-256 header (e.g., "sha256=abc123...")
     * @return true if signature is valid
     */
    public boolean isValid(String payload, String signature) {
        if (appSecret == null || appSecret.isBlank()) {
            log.warn("WhatsApp app secret not configured — skipping signature validation");
            return true; // Allow in dev mode
        }

        if (signature == null || !signature.startsWith("sha256=")) {
            log.warn("Missing or malformed X-Hub-Signature-256 header");
            return false;
        }

        try {
            String expectedHash = signature.substring(7); // Remove "sha256=" prefix
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hmacBytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            StringBuilder computed = new StringBuilder();
            for (byte b : hmacBytes) {
                computed.append(String.format("%02x", b));
            }

            boolean valid = computed.toString().equals(expectedHash);
            if (!valid) {
                log.warn("Webhook signature validation failed");
            }
            return valid;

        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("Signature validation error", e);
            return false;
        }
    }
}
