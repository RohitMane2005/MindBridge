package com.mindbridge.marathi.dto.ai;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Request payload sent from Spring Boot to FastAPI AI service.
 */
@Data
@Builder
public class AIProcessRequest {

    private String userId;
    private String message;
    private String inputType;       // "text" or "voice"
    private String sessionId;
    private String languagePref;
    private byte[] audioData;       // raw audio bytes for voice notes
    private String audioMimeType;

    private List<MoodHistoryItem> moodHistory;
    private List<String> emotionalThemes;
    private List<ConversationTurn> conversationHistory;
    private boolean hasCrisisHistory;

    @Data
    @Builder
    public static class MoodHistoryItem {
        private int moodScore;
        private int stressLevel;
        private String sleepQuality;
        private String energyLevel;
        private String recordedAt;
    }

    @Data
    @Builder
    public static class ConversationTurn {
        private String role;
        private String content;
    }
}
