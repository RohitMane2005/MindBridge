package com.mindbridge.marathi.service;

import com.mindbridge.marathi.dto.webhook.WhatsAppMessage;
import com.mindbridge.marathi.entity.User;
import com.mindbridge.marathi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

/**
 * Manages user lifecycle: creation, onboarding, and profile updates.
 * Onboarding state machine: NEW → LANGUAGE_SELECTED → CHECKIN_TIME_SET → ONBOARDED
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final WhatsAppMessageService whatsAppMessageService;
    private final SessionService sessionService;

    /**
     * Find existing user by WhatsApp number or create a new one.
     */
    @Transactional
    public User findOrCreateUser(String whatsappNumber, String contactName) {
        return userRepository.findByWhatsappNumber(whatsappNumber)
                .orElseGet(() -> {
                    log.info("Creating new user: {}", whatsappNumber);
                    User newUser = User.builder()
                            .whatsappNumber(whatsappNumber)
                            .name(contactName)
                            .languagePref("marathi")
                            .onboardingState("NEW")
                            .build();
                    return userRepository.save(newUser);
                });
    }

    /**
     * Handle onboarding flow based on current state.
     */
    public void handleOnboarding(User user, WhatsAppMessage message) {
        String state = user.getOnboardingState();
        String phone = user.getWhatsappNumber();

        switch (state) {
            case "NEW" -> {
                // Send welcome message
                String welcome = """
                    🧡 *MindBridge Marathi* मध्ये तुमचं स्वागत आहे!

                    मी तुमचा भावनिक support companion आहे.
                    तुम्ही माझ्याशी Marathi, Hinglish किंवा English मध्ये बोलू शकता.

                    ⚠️ मी therapist नाही, पण तुमचं ऐकण्यासाठी मी नेहमी available आहे.

                    तुम्हाला कोणत्या भाषेत बोलायचं आहे?
                    """;
                whatsAppMessageService.sendInteractiveButtons(phone, welcome,
                        "onboard_lang_mr", "मराठी",
                        "onboard_lang_hi", "Hinglish",
                        "onboard_lang_mix", "Mixed");
                updateState(user, "AWAITING_LANGUAGE");
            }
            case "AWAITING_LANGUAGE" -> {
                // Default to marathi if text response instead of button
                user.setLanguagePref("marathi");
                updateState(user, "LANGUAGE_SELECTED");
                askCheckinTime(user);
            }
            case "LANGUAGE_SELECTED" -> askCheckinTime(user);
            case "AWAITING_CHECKIN_TIME" -> {
                // Parse time or default to 9pm
                user.setCheckinTime(LocalTime.of(21, 0));
                completeOnboarding(user);
            }
            default -> completeOnboarding(user);
        }
    }

    /**
     * Handle interactive button responses during onboarding.
     */
    @Transactional
    public void handleOnboardingInteractive(User user, String replyId, String replyTitle) {
        switch (replyId) {
            case "onboard_lang_mr" -> {
                user.setLanguagePref("marathi");
                userRepository.save(user);
                updateState(user, "LANGUAGE_SELECTED");
                askCheckinTime(user);
            }
            case "onboard_lang_hi" -> {
                user.setLanguagePref("hinglish");
                userRepository.save(user);
                updateState(user, "LANGUAGE_SELECTED");
                askCheckinTime(user);
            }
            case "onboard_lang_mix" -> {
                user.setLanguagePref("mixed");
                userRepository.save(user);
                updateState(user, "LANGUAGE_SELECTED");
                askCheckinTime(user);
            }
            case "onboard_time_morning" -> {
                user.setCheckinTime(LocalTime.of(8, 0));
                completeOnboarding(user);
            }
            case "onboard_time_evening" -> {
                user.setCheckinTime(LocalTime.of(18, 0));
                completeOnboarding(user);
            }
            case "onboard_time_night" -> {
                user.setCheckinTime(LocalTime.of(21, 0));
                completeOnboarding(user);
            }
        }
    }

    private void askCheckinTime(User user) {
        String msg = """
            तुम्हाला daily mood check-in कधी हवं?
            (रोज मी तुम्हाला एक छोटा check-in पाठवेन)
            """;
        whatsAppMessageService.sendInteractiveButtons(user.getWhatsappNumber(), msg,
                "onboard_time_morning", "सकाळी 8:00",
                "onboard_time_evening", "संध्याकाळी 6:00",
                "onboard_time_night", "रात्री 9:00");
        updateState(user, "AWAITING_CHECKIN_TIME");
    }

    @Transactional
    private void completeOnboarding(User user) {
        updateState(user, "ONBOARDED");

        String welcome = """
            ✅ Setup पूर्ण झालं!

            तुम्ही आता माझ्याशी कधीही बोलू शकता.

            काही commands:
            📊 *mood* — Daily mood check-in
            📝 *journal* — Emotional journaling

            किंवा फक्त तुम्हाला काय वाटतंय ते सांगा — मी ऐकतोय. 🧡
            """;
        whatsAppMessageService.sendText(user.getWhatsappNumber(), welcome);
    }

    @Transactional
    private void updateState(User user, String newState) {
        user.setOnboardingState(newState);
        userRepository.save(user);
        log.info("User {} onboarding state: {}", user.getWhatsappNumber(), newState);
    }
}
