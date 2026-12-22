package com.mindbridge.marathi.service;

import com.mindbridge.marathi.entity.MoodEntry;
import com.mindbridge.marathi.entity.User;
import com.mindbridge.marathi.repository.MoodEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Daily mood check-in flow using WhatsApp interactive buttons.
 * Flow: mood_score → stress_level → sleep_quality → energy_level → save
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MoodTrackerService {

    private final WhatsAppMessageService whatsAppMessageService;
    private final SessionService sessionService;
    private final MoodEntryRepository moodEntryRepository;

    public void startMoodCheckIn(User user) {
        String userId = user.getId().toString();
        sessionService.setMode(userId, "MOOD_CHECKIN");
        sessionService.setSessionData(userId, "mood_step", "mood_score");

        whatsAppMessageService.sendInteractiveButtons(user.getWhatsappNumber(),
            "📊 *Daily Mood Check-in*\n\nआज तुम्हाला कसं वाटतंय?",
            "mood_score_5", "खूप छान 😄",
            "mood_score_3", "ठीक आहे 😐",
            "mood_score_1", "बरं नाही 😔");
    }

    public void handleInteractiveResponse(User user, String replyId, String replyTitle) {
        String userId = user.getId().toString();
        Object step = sessionService.getSessionData(userId, "mood_step");
        if (step == null) step = "mood_score";

        switch (step.toString()) {
            case "mood_score" -> {
                int score = replyId.contains("5") ? 5 : replyId.contains("3") ? 3 : 1;
                sessionService.setSessionData(userId, "mood_value", String.valueOf(score));
                sessionService.setSessionData(userId, "mood_step", "stress_level");
                whatsAppMessageService.sendInteractiveButtons(user.getWhatsappNumber(),
                    "तुमचा stress level कसा आहे?",
                    "mood_stress_1", "कमी 😌",
                    "mood_stress_3", "मध्यम 😰",
                    "mood_stress_5", "खूप जास्त 😵");
            }
            case "stress_level" -> {
                int stress = replyId.contains("5") ? 5 : replyId.contains("3") ? 3 : 1;
                sessionService.setSessionData(userId, "stress_value", String.valueOf(stress));
                sessionService.setSessionData(userId, "mood_step", "sleep_quality");
                whatsAppMessageService.sendInteractiveButtons(user.getWhatsappNumber(),
                    "काल रात्री झोप कशी झाली?",
                    "mood_sleep_good", "चांगली 😴",
                    "mood_sleep_okay", "ठीक 😐",
                    "mood_sleep_poor", "खराब 😫");
            }
            case "sleep_quality" -> {
                String sleep = replyId.contains("good") ? "good" : replyId.contains("okay") ? "okay" : "poor";
                sessionService.setSessionData(userId, "sleep_value", sleep);
                sessionService.setSessionData(userId, "mood_step", "energy_level");
                whatsAppMessageService.sendInteractiveButtons(user.getWhatsappNumber(),
                    "आज energy level कसं आहे?",
                    "mood_energy_high", "High ⚡",
                    "mood_energy_medium", "Medium 🔋",
                    "mood_energy_low", "Low 🪫");
            }
            case "energy_level" -> {
                String energy = replyId.contains("high") ? "high" : replyId.contains("medium") ? "medium" : "low";
                saveMoodEntry(user, userId, energy);
            }
        }
    }

    public void handleMoodResponse(User user, String text) {
        // Fallback text-based mood handling
        handleInteractiveResponse(user, "mood_score_3", text);
    }

    @Transactional
    private void saveMoodEntry(User user, String userId, String energy) {
        Object moodVal = sessionService.getSessionData(userId, "mood_value");
        Object stressVal = sessionService.getSessionData(userId, "stress_value");
        Object sleepVal = sessionService.getSessionData(userId, "sleep_value");

        MoodEntry entry = MoodEntry.builder()
                .user(user)
                .moodScore(moodVal != null ? Short.parseShort(moodVal.toString()) : 3)
                .stressLevel(stressVal != null ? Short.parseShort(stressVal.toString()) : 3)
                .sleepQuality(sleepVal != null ? sleepVal.toString() : "okay")
                .energyLevel(energy)
                .build();
        moodEntryRepository.save(entry);

        sessionService.clearMode(userId);
        whatsAppMessageService.sendText(user.getWhatsappNumber(),
            "✅ Mood check-in saved!\n\nतुमची काळजी घेणं माझ्यासाठी महत्त्वाचं आहे. तुम्हाला बोलायचं असेल तर मी इथे आहे. 🧡");
        log.info("Mood entry saved for user: {}", userId);
    }
}
