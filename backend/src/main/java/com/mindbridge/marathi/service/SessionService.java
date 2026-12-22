package com.mindbridge.marathi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

/**
 * Redis-backed session management.
 * Tracks: current conversation mode, active session ID, and context state.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SessionService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final Duration SESSION_TIMEOUT = Duration.ofMinutes(30);
    private static final String MODE_KEY_PREFIX = "session:mode:";
    private static final String SESSION_ID_KEY_PREFIX = "session:id:";

    /**
     * Get current conversation mode for a user.
     * Returns: CHAT, MOOD_CHECKIN, or JOURNALING
     */
    public String getCurrentMode(String userId) {
        Object mode = redisTemplate.opsForValue().get(MODE_KEY_PREFIX + userId);
        return mode != null ? mode.toString() : "CHAT";
    }

    /**
     * Set the conversation mode for a user.
     */
    public void setMode(String userId, String mode) {
        redisTemplate.opsForValue().set(MODE_KEY_PREFIX + userId, mode, SESSION_TIMEOUT);
        log.debug("Session mode set: userId={}, mode={}", userId, mode);
    }

    /**
     * Clear session mode (returns to CHAT).
     */
    public void clearMode(String userId) {
        redisTemplate.delete(MODE_KEY_PREFIX + userId);
    }

    /**
     * Get or create a session ID for the current conversation.
     * Sessions expire after 30 minutes of inactivity.
     */
    public String getOrCreateSessionId(String userId) {
        String key = SESSION_ID_KEY_PREFIX + userId;
        Object existingId = redisTemplate.opsForValue().get(key);

        if (existingId != null) {
            // Refresh timeout
            redisTemplate.expire(key, SESSION_TIMEOUT);
            return existingId.toString();
        }

        // Create new session
        String newSessionId = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(key, newSessionId, SESSION_TIMEOUT);
        log.info("New session created: userId={}, sessionId={}", userId, newSessionId);
        return newSessionId;
    }

    /**
     * Store arbitrary session data.
     */
    public void setSessionData(String userId, String key, Object value) {
        String fullKey = "session:data:" + userId + ":" + key;
        redisTemplate.opsForValue().set(fullKey, value, SESSION_TIMEOUT);
    }

    /**
     * Retrieve session data.
     */
    public Object getSessionData(String userId, String key) {
        return redisTemplate.opsForValue().get("session:data:" + userId + ":" + key);
    }

    /**
     * Clear all session data for a user.
     */
    public void clearSession(String userId) {
        redisTemplate.delete(MODE_KEY_PREFIX + userId);
        redisTemplate.delete(SESSION_ID_KEY_PREFIX + userId);
    }
}
