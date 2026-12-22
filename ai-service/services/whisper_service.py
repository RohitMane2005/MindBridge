"""
Whisper Service — Marathi voice note transcription via OpenAI Whisper API.
"""

import base64
import tempfile
import logging
from openai import OpenAI
from config import get_settings

logger = logging.getLogger(__name__)


class WhisperService:
    def __init__(self):
        settings = get_settings()
        self.client = OpenAI(api_key=settings.openai_api_key) if settings.openai_api_key else None

    def transcribe(self, audio_base64: str) -> str | None:
        """
        Transcribe base64-encoded audio to Marathi text using Whisper API.
        Uses language="mr" hint and emotional vocabulary prompt for accuracy.
        """
        if not self.client:
            logger.error("OpenAI client not configured — cannot transcribe")
            return None

        try:
            audio_bytes = base64.b64decode(audio_base64)

            with tempfile.NamedTemporaryFile(suffix=".ogg", delete=True) as tmp:
                tmp.write(audio_bytes)
                tmp.flush()
                tmp.seek(0)

                response = self.client.audio.transcriptions.create(
                    model="whisper-1",
                    file=tmp,
                    language="mr",  # Marathi language hint
                    prompt=(
                        "मला वाटतं, मी खूप stressed आहे, "
                        "परीक्षा, नोकरी, कुटुंब, एकटेपणा, "
                        "tension, pressure, anxiety, sad, "
                        "बरं वाटत नाही, काळजी वाटते"
                    ),
                )
                text = response.text.strip()
                logger.info(f"Whisper transcription: {text[:100]}...")
                return text if text else None

        except Exception as e:
            logger.error(f"Whisper transcription failed: {e}")
            return None
