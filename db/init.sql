-- ══════════════════════════════════════════════
-- MindBridge Marathi — Database Schema
-- PostgreSQL 15+
-- ══════════════════════════════════════════════

-- Enable UUID generation
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ── Users ──
CREATE TABLE users (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    whatsapp_number VARCHAR(20) NOT NULL UNIQUE,
    name            VARCHAR(100),
    language_pref   VARCHAR(10) NOT NULL DEFAULT 'marathi',
    onboarding_state VARCHAR(20) NOT NULL DEFAULT 'NEW',
    checkin_time    TIME,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_whatsapp ON users(whatsapp_number);

-- ── Messages ──
CREATE TABLE messages (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role        VARCHAR(10) NOT NULL CHECK (role IN ('user', 'assistant')),
    content     TEXT NOT NULL,
    input_type  VARCHAR(10) NOT NULL DEFAULT 'text' CHECK (input_type IN ('text', 'voice')),
    session_id  UUID NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_messages_user_id ON messages(user_id);
CREATE INDEX idx_messages_session_id ON messages(session_id);
CREATE INDEX idx_messages_created_at ON messages(created_at);

-- ── Mood Entries ──
CREATE TABLE mood_entries (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    mood_score      SMALLINT NOT NULL CHECK (mood_score BETWEEN 1 AND 5),
    stress_level    SMALLINT NOT NULL CHECK (stress_level BETWEEN 1 AND 5),
    sleep_quality   VARCHAR(10) NOT NULL CHECK (sleep_quality IN ('good', 'okay', 'poor')),
    energy_level    VARCHAR(10) NOT NULL CHECK (energy_level IN ('high', 'medium', 'low')),
    recorded_at     TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_mood_entries_user_id ON mood_entries(user_id);
CREATE INDEX idx_mood_entries_recorded_at ON mood_entries(recorded_at);

-- ── Emotional Themes ──
CREATE TABLE emotional_themes (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    theme       VARCHAR(100) NOT NULL,
    frequency   INTEGER NOT NULL DEFAULT 1,
    last_seen   TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(user_id, theme)
);

CREATE INDEX idx_emotional_themes_user_id ON emotional_themes(user_id);

-- ── Crisis Events ──
CREATE TABLE crisis_events (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    trigger_message_id  UUID REFERENCES messages(id),
    severity            VARCHAR(20) NOT NULL CHECK (severity IN ('low', 'medium', 'high')),
    matched_patterns    TEXT[],
    response_sent       TEXT NOT NULL,
    escalated           BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_crisis_events_user_id ON crisis_events(user_id);
CREATE INDEX idx_crisis_events_created_at ON crisis_events(created_at);

-- ── Journal Entries ──
CREATE TABLE journal_entries (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    prompt      TEXT NOT NULL,
    entry       TEXT NOT NULL,
    session_id  UUID,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_journal_entries_user_id ON journal_entries(user_id);
CREATE INDEX idx_journal_entries_created_at ON journal_entries(created_at);

-- ══════════════════════════════════════════════
-- Seed: Default journal prompts rotation table
-- ══════════════════════════════════════════════
CREATE TABLE journal_prompts (
    id          SERIAL PRIMARY KEY,
    prompt_mr   TEXT NOT NULL,
    prompt_en   TEXT NOT NULL,
    theme       VARCHAR(50) NOT NULL,
    active      BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO journal_prompts (prompt_mr, prompt_en, theme) VALUES
('आज तुला कोणती गोष्ट सर्वात जास्त disturb केली?', 'What disturbed you the most today?', 'stress'),
('आज तुला कशाबद्दल grateful वाटतंय?', 'What are you grateful for today?', 'gratitude'),
('सध्या तुला सर्वात जास्त कशाची काळजी वाटतेय?', 'What worries you the most right now?', 'anxiety'),
('आज तू स्वतःसाठी काय केलंस?', 'What did you do for yourself today?', 'self_care'),
('तुझ्या मनात सध्या कोणता विचार सतत येतोय?', 'What thought keeps coming to your mind?', 'reflection'),
('आज कोणत्या व्यक्तीने तुला बरं वाटवलं?', 'Who made you feel better today?', 'connection'),
('तुला सध्या कशाची सर्वात जास्त भीती वाटते?', 'What scares you the most right now?', 'fear'),
('तुझ्या आयुष्यात सध्या काय बदलायला हवं असं तुला वाटतं?', 'What do you feel needs to change in your life?', 'change'),
('आज तू कोणती चूक केलीस जी तुला शिकवून गेली?', 'What mistake did you make today that taught you something?', 'growth'),
('तुझ्या मनातला सर्वात मोठा दबाव कोणता आहे?', 'What is the biggest pressure on your mind?', 'pressure'),
('आज तुला कोणत्या गोष्टीने हसवलं?', 'What made you smile today?', 'joy'),
('तू कोणाशी तरी मनमोकळं बोलायला हवं असं तुला वाटतं का?', 'Do you feel like you need to talk openly to someone?', 'loneliness'),
('तुझ्या future बद्दल तुला काय वाटतं?', 'How do you feel about your future?', 'career'),
('आज तू कोणता decision घेतलास जो कठीण होता?', 'What tough decision did you make today?', 'decision'),
('तुझ्या family मध्ये सध्या काय चालू आहे?', 'What is going on in your family right now?', 'family');
