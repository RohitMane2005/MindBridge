package com.mindbridge.marathi.service;

import com.mindbridge.marathi.dto.webhook.WhatsAppMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Routes incoming WhatsApp messages to the appropriate handler
 * based on message type and current user session state.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MessageRouterService {

    private final UserService userService;
    private final SessionService sessionService;
    private final ChatService chatService;
    private final VoiceNoteService voiceNoteService;
    private final MoodTrackerService moodTrackerService;
    private final JournalService journalService;
    private final WhatsAppMessageService whatsAppMessageService;

    /**
     * Async entry point — called from webhook controller.
     * Routes based on message type and session state.
     */
    @Async("webhookExecutor")
    public void routeMessageAsync(WhatsAppMessage message, String contactName) {
        try {
            String phoneNumber = message.getFrom();
            log.info("Routing message from {} — type: {}", phoneNumber, message.getType());

            // Step 1: Find or create user
            var user = userService.findOrCreateUser(phoneNumber, contactName);

            // Step 2: Handle onboarding if not complete
            if (!"ONBOARDED".equals(user.getOnboardingState())) {
                userService.handleOnboarding(user, message);
                return;
            }

            // Step 3: Check current session mode
            String sessionMode = sessionService.getCurrentMode(user.getId().toString());

            // Step 4: Route by message type
            switch (message.getType()) {
                case "text" -> handleTextMessage(user, message, sessionMode);
                case "audio" -> handleAudioMessage(user, message);
                case "interactive" -> handleInteractiveMessage(user, message, sessionMode);
                default -> {
                    log.info("Unsupported message type: {}", message.getType());
                    whatsAppMessageService.sendText(phoneNumber,
                        "सध्या मी फक्त text आणि voice messages ला reply करू शकतो. 😊");
                }
            }

        } catch (Exception e) {
            log.error("Error processing message from {}", message.getFrom(), e);
            try {
                whatsAppMessageService.sendText(message.getFrom(),
                    "काहीतरी चुकलं... कृपया पुन्हा प्रयत्न करा. 🙏");
            } catch (Exception sendError) {
                log.error("Failed to send error message", sendError);
            }
        }
    }

    private void handleTextMessage(com.mindbridge.marathi.entity.User user,
                                    WhatsAppMessage message, String sessionMode) {
        String text = message.getText() != null ? message.getText().getBody() : "";

        // Check for special commands
        if (text.equalsIgnoreCase("/mood") || text.equalsIgnoreCase("mood")) {
            moodTrackerService.startMoodCheckIn(user);
            return;
        }
        if (text.equalsIgnoreCase("/journal") || text.equalsIgnoreCase("journal")) {
            journalService.startJournaling(user);
            return;
        }

        // Route based on session mode
        switch (sessionMode) {
            case "MOOD_CHECKIN" -> moodTrackerService.handleMoodResponse(user, text);
            case "JOURNALING" -> journalService.handleJournalResponse(user, text);
            default -> chatService.handleChat(user, text, "text");
        }
    }

    private void handleAudioMessage(com.mindbridge.marathi.entity.User user,
                                     WhatsAppMessage message) {
        if (message.getAudio() != null) {
            voiceNoteService.handleVoiceNote(user, message.getAudio().getId(),
                    message.getAudio().getMimeType());
        }
    }

    private void handleInteractiveMessage(com.mindbridge.marathi.entity.User user,
                                           WhatsAppMessage message, String sessionMode) {
        if (message.getInteractive() == null) return;

        String replyId = null;
        String replyTitle = null;

        if (message.getInteractive().getButtonReply() != null) {
            replyId = message.getInteractive().getButtonReply().getId();
            replyTitle = message.getInteractive().getButtonReply().getTitle();
        } else if (message.getInteractive().getListReply() != null) {
            replyId = message.getInteractive().getListReply().getId();
            replyTitle = message.getInteractive().getListReply().getTitle();
        }

        if (replyId != null) {
            if (replyId.startsWith("mood_")) {
                moodTrackerService.handleInteractiveResponse(user, replyId, replyTitle);
            } else if (replyId.startsWith("journal_")) {
                journalService.handleInteractiveResponse(user, replyId, replyTitle);
            } else if (replyId.startsWith("onboard_")) {
                userService.handleOnboardingInteractive(user, replyId, replyTitle);
            }
        }
    }
}
