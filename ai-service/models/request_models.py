from pydantic import BaseModel
from typing import Optional


class MoodHistoryItem(BaseModel):
    mood_score: int
    stress_level: int
    sleep_quality: str
    energy_level: str
    recorded_at: str


class ConversationTurn(BaseModel):
    role: str
    content: str


class AIProcessRequest(BaseModel):
    user_id: str
    message: str
    input_type: str = "text"
    session_id: str = ""
    language_pref: str = "marathi"
    audio_data: Optional[str] = None  # base64 encoded audio
    audio_mime_type: Optional[str] = None
    mood_history: list[MoodHistoryItem] = []
    emotional_themes: list[str] = []
    conversation_history: list[ConversationTurn] = []
    has_crisis_history: bool = False
