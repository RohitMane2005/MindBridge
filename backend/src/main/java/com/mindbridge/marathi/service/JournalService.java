package com.mindbridge.marathi.service;

import com.mindbridge.marathi.entity.JournalEntry;
import com.mindbridge.marathi.entity.User;
import com.mindbridge.marathi.repository.JournalEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

/**
 * AI-guided emotional journaling with Marathi prompts.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JournalService {

    private final WhatsAppMessageService whatsAppMessageService;
    private final SessionService sessionService;
    private final JournalEntryRepository journalEntryRepository;

    private static final List<String> PROMPTS = List.of(
        "आज तुला कोणती गोष्ट सर्वात जास्त disturb केली?",
        "आज तुला कशाबद्दल grateful वाटतंय?",
        "सध्या तुला सर्वात जास्त कशाची काळजी वाटतेय?",
        "आज तू स्वतःसाठी काय केलंस?",
        "तुझ्या मनात सध्या कोणता विचार सतत येतोय?",
        "आज कोणत्या व्यक्तीने तुला बरं वाटवलं?",
        "तुला सध्या कशाची सर्वात जास्त भीती वाटते?",
        "आज तुला कोणत्या गोष्टीने हसवलं?",
        "तू कोणाशी तरी मनमोकळं बोलायला हवं असं वाटतं का?",
        "तुझ्या future बद्दल तुला काय वाटतं?"
    );

    private final Random random = new Random();

    public void startJournaling(User user) {
        String userId = user.getId().toString();
        sessionService.setMode(userId, "JOURNALING");

        String prompt = PROMPTS.get(random.nextInt(PROMPTS.size()));
        sessionService.setSessionData(userId, "journal_prompt", prompt);

        whatsAppMessageService.sendText(user.getWhatsappNumber(),
            "📝 *Emotional Journal*\n\n" + prompt +
            "\n\nतुम्हाला जे वाटतंय ते मोकळेपणाने लिहा. कोणीही judge नाही करणार. 🧡");
    }

    @Transactional
    public void handleJournalResponse(User user, String text) {
        String userId = user.getId().toString();
        Object prompt = sessionService.getSessionData(userId, "journal_prompt");

        JournalEntry entry = JournalEntry.builder()
                .user(user)
                .prompt(prompt != null ? prompt.toString() : "Free writing")
                .entry(text)
                .build();
        journalEntryRepository.save(entry);

        sessionService.clearMode(userId);
        whatsAppMessageService.sendText(user.getWhatsappNumber(),
            "✅ Journal entry saved!\n\nतुम्ही हे लिहून खूप चांगलं केलंत. " +
            "स्वतःच्या भावना व्यक्त करणं हे strength आहे. 💪🧡");
        log.info("Journal entry saved for user: {}", userId);
    }

    public void handleInteractiveResponse(User user, String replyId, String replyTitle) {
        startJournaling(user);
    }
}
