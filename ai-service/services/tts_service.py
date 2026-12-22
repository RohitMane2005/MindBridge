"""
TTS Service — Marathi text-to-speech via OpenAI TTS API.
Generates voice responses for voice note conversations.
"""

import base64
import logging
from openai import OpenAI
from config import get_settings

logger = logging.getLogger(__name__)


class TTSService:
    def __init__(self):
        settings = get_settings()
        self.client = OpenAI(api_key=settings.openai_api_key) if settings.openai_api_key else None

    def synthesize(self, text: str) -> str | None:
        """
        Convert text to speech using OpenAI TTS API.
        Returns base64-encoded audio or None on failure.
        """
        if not self.client:
            logger.warning("OpenAI client not configured — skipping TTS")
            return None

        try:
            response = self.client.audio.speech.create(
                model="tts-1",
                voice="nova",  # Warm, friendly voice
                input=text,
                response_format="opus",
            )

            audio_bytes = response.content
            audio_b64 = base64.b64encode(audio_bytes).decode("utf-8")
            logger.info(f"TTS generated: {len(audio_bytes)} bytes")
            return audio_b64

        except Exception as e:
            logger.error(f"TTS synthesis failed: {e}")
            return None
