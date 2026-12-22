package com.mindbridge.marathi.service;

import com.mindbridge.marathi.dto.ai.AIProcessRequest;
import com.mindbridge.marathi.dto.ai.AIProcessResponse;
import com.mindbridge.marathi.entity.*;
import com.mindbridge.marathi.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Core chat service — orchestrates the AI conversation flow.
 * Builds context, calls AI service, persists messages, handles crisis events.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final AIGatewayService aiGatewayService;
    private final WhatsAppMessageService whatsAppMessageService;
    private final SessionService sessionService;
    private final MessageRepository messageRepository;
    private final MoodEntryRepository moodEntryRepository;
    private final EmotionalThemeRepository emotionalThemeRepository;
    private final CrisisEventRepository crisisEventRepository;

    @Transactional
    public void handleChat(User user, String messageText, String inputType) {
        String userId = user.getId().toString();
        String sessionId = sessionService.getOrCreateSessionId(userId);

        // 1. Persist user message
        Message userMsg = Message.builder()
                .user(user).role("user").content(messageText)
                .inputType(inputType).sessionId(UUID.fromString(sessionId))
                .build();
        messageRepository.save(userMsg);

        // 2. Build context
        List<Message> history = messageRepository.findRecentByUserIdAndSessionId(
                user.getId(), UUID.fromString(sessionId), 10);
        var moodHistory = moodEntryRepository.findByUserIdAndRecordedAtAfterOrderByRecordedAtDesc(
                user.getId(), LocalDateTime.now().minusDays(7));
        var themes = emotionalThemeRepository.findTop5ByUserIdOrderByFrequencyDesc(user.getId());
        boolean hasCrisis = crisisEventRepository.countByUserId(user.getId()) > 0;

        // 3. Build AI request
        var conversationTurns = history.stream()
                .map(m -> AIProcessRequest.ConversationTurn.builder()
                        .role(m.getRole()).content(m.getContent()).build())
                .toList();

        var moodItems = moodHistory.stream()
                .map(m -> AIProcessRequest.MoodHistoryItem.builder()
                        .moodScore(m.getMoodScore()).stressLevel(m.getStressLevel())
                        .sleepQuality(m.getSleepQuality()).energyLevel(m.getEnergyLevel())
                        .recordedAt(m.getRecordedAt().toString()).build())
                .toList();

        var themeNames = themes.stream().map(EmotionalTheme::getTheme).toList();

        AIProcessRequest request = AIProcessRequest.builder()
                .userId(userId).message(messageText).inputType(inputType)
                .sessionId(sessionId).languagePref(user.getLanguagePref())
                .conversationHistory(conversationTurns).moodHistory(moodItems)
                .emotionalThemes(themeNames).hasCrisisHistory(hasCrisis)
                .build();

        // 4. Call AI service
        AIProcessResponse response = aiGatewayService.processMessage(request);
        if (response == null) {
            whatsAppMessageService.sendText(user.getWhatsappNumber(),
                "माफ करा, सध्या मला काहीतरी technical issue आहे. कृपया थोड्या वेळाने पुन्हा प्रयत्न करा. 🙏");
            return;
        }

        // 5. Handle crisis if detected
        if (response.isCrisisDetected()) {
            handleCrisisEvent(user, userMsg, response);
        }

        // 6. Persist AI response
        Message aiMsg = Message.builder()
                .user(user).role("assistant").content(response.getResponse())
                .inputType("text").sessionId(UUID.fromString(sessionId))
                .build();
        messageRepository.save(aiMsg);

        // 7. Update emotional themes
        if (response.getThemesDetected() != null) {
            updateThemes(user, response.getThemesDetected());
        }

        // 8. Send response to user
        whatsAppMessageService.sendText(user.getWhatsappNumber(), response.getResponse());
    }

    private void handleCrisisEvent(User user, Message triggerMsg, AIProcessResponse response) {
        CrisisEvent event = CrisisEvent.builder()
                .user(user).triggerMessageId(triggerMsg.getId())
                .severity(response.getCrisisLevel() != null ? response.getCrisisLevel() : "medium")
                .responseSent(response.getResponse()).escalated(false)
                .build();
        crisisEventRepository.save(event);
        log.warn("CRISIS DETECTED — userId: {}, severity: {}", user.getId(), event.getSeverity());
    }

    @Transactional
    private void updateThemes(User user, List<String> detectedThemes) {
        for (String theme : detectedThemes) {
            emotionalThemeRepository.findByUserIdAndTheme(user.getId(), theme)
                .ifPresentOrElse(
                    existing -> {
                        existing.setFrequency(existing.getFrequency() + 1);
                        existing.setLastSeen(LocalDateTime.now());
                        emotionalThemeRepository.save(existing);
                    },
                    () -> emotionalThemeRepository.save(EmotionalTheme.builder()
                        .user(user).theme(theme).frequency(1)
                        .lastSeen(LocalDateTime.now()).build())
                );
        }
    }
}
