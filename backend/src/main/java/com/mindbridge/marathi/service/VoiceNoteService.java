package com.mindbridge.marathi.service;

import com.mindbridge.marathi.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Handles voice note processing: download audio → forward to AI service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VoiceNoteService {

    private final WhatsAppMessageService whatsAppMessageService;
    private final ChatService chatService;

    public void handleVoiceNote(User user, String mediaId, String mimeType) {
        log.info("Processing voice note for user: {}, mediaId: {}", user.getId(), mediaId);

        try {
            // Download audio from WhatsApp
            byte[] audioData = whatsAppMessageService.downloadMedia(mediaId);
            if (audioData == null || audioData.length == 0) {
                whatsAppMessageService.sendText(user.getWhatsappNumber(),
                    "Voice note download करता आली नाही. कृपया पुन्हा पाठवा. 🎤");
                return;
            }

            // For MVP: send a processing indicator
            whatsAppMessageService.sendText(user.getWhatsappNumber(), "🎤 तुमचं voice note ऐकतोय...");

            // Forward to chat service with voice type
            // The AI service will handle Whisper transcription
            String base64Audio = java.util.Base64.getEncoder().encodeToString(audioData);
            chatService.handleChat(user, "[VOICE:" + base64Audio + "]", "voice");

        } catch (Exception e) {
            log.error("Voice note processing failed", e);
            whatsAppMessageService.sendText(user.getWhatsappNumber(),
                "Voice note process करताना error आली. Text मध्ये सांगा. 🙏");
        }
    }
}
