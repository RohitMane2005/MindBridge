# MindBridge Marathi 🧡

**Marathi-First AI Emotional Wellness Companion — WhatsApp Native**

> "तुमचा भावनिक support companion — Marathi मध्ये."

---

## 🏗️ Architecture

```
┌──────────────┐     ┌────────────────┐     ┌──────────────┐
│   WhatsApp   │────▶│  Spring Boot   │────▶│   FastAPI     │
│   User       │◀────│  Backend :8080 │◀────│   AI :8001    │
└──────────────┘     └───────┬────────┘     └───────┬──────┘
                             │                       │
                     ┌───────▼────────┐     ┌───────▼──────┐
                     │  PostgreSQL    │     │  OpenAI API  │
                     │  (Supabase)    │     │  GPT-4o      │
                     └────────────────┘     │  Whisper     │
                     ┌────────────────┐     │  TTS         │
                     │  Redis         │     └──────────────┘
                     │  Session Cache │
                     └────────────────┘
```

## 📁 Project Structure

| Service | Tech | Port | Purpose |
|---------|------|------|---------|
| `backend/` | Java Spring Boot 3.3 | 8080 | WhatsApp webhook, routing, business logic |
| `ai-service/` | Python FastAPI | 8001 | Safety → Prompt → LLM → Filter pipeline |
| `landing-page/` | Next.js | 3000 | Marketing site |

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Python 3.11+
- Node.js 18+
- Docker (for PostgreSQL + Redis)

### 1. Start Infrastructure
```bash
docker-compose up -d
```

### 2. Configure Environment
```bash
cp .env.example .env
# Fill in your API keys
```

### 3. Start AI Service
```bash
cd ai-service
pip install -r requirements.txt
python main.py
```

### 4. Start Backend
```bash
cd backend
mvn spring-boot:run
```

### 5. Start Landing Page
```bash
cd landing-page
npm run dev
```

### 6. Expose for WhatsApp (development)
```bash
ngrok http 8080
# Copy the HTTPS URL to Meta Developer Dashboard → WhatsApp → Webhook URL
```

## 🔑 API Keys Needed

| Service | Key | Get it from |
|---------|-----|-------------|
| WhatsApp | `WHATSAPP_ACCESS_TOKEN` | [Meta Developer Portal](https://developers.facebook.com/) |
| OpenAI | `OPENAI_API_KEY` | [OpenAI Platform](https://platform.openai.com/) |
| Anthropic | `ANTHROPIC_API_KEY` | [Anthropic Console](https://console.anthropic.com/) |

## 🛡️ Safety

Crisis detection runs **before** any LLM call. Every message passes through the safety layer.

**Helplines:**
- iCall: 9152987821
- Vandrevala Foundation: 1860-2662-345
- AASRA: 9820466726

## ⚠️ Disclaimer

MindBridge is NOT therapy, medical advice, or psychiatric treatment.
It is an emotional support companion. For serious mental health concerns, please seek professional help.

---

*Made with 🧡 for Maharashtra*
