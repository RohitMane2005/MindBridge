from pydantic import BaseModel
from typing import Optional


class AIProcessResponse(BaseModel):
    response: str
    crisis_detected: bool = False
    crisis_level: Optional[str] = None
    themes_detected: list[str] = []
    audio_response_base64: Optional[str] = None
    transcribed_text: Optional[str] = None
