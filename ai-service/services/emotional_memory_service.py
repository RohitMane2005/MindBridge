"""
Emotional Memory Service — Extracts and tracks emotional themes.
"""

import logging

logger = logging.getLogger(__name__)


class EmotionalMemoryService:
    """
    Manages emotional memory for user personalization.
    Theme extraction is handled by LLMService.extract_themes().
    This service provides additional context retrieval utilities.
    """

    THEME_LABELS = {
        "exam_pressure": "परीक्षा / academic pressure",
        "career_anxiety": "करिअर / नोकरी anxiety",
        "loneliness": "एकटेपणा",
        "family_pressure": "कुटुंबाचा दबाव",
        "relationship_stress": "relationship stress",
        "burnout": "burnout / थकवा",
        "identity_confusion": "identity confusion",
        "financial_stress": "पैशांची चिंता",
        "self_doubt": "self-doubt / आत्मविश्वासाची कमी",
        "health_anxiety": "आरोग्याची चिंता",
        "social_anxiety": "social anxiety",
        "grief": "दुःख / हरवलेपणा",
    }

    def get_theme_label(self, theme: str) -> str:
        return self.THEME_LABELS.get(theme, theme)

    def summarize_themes(self, themes: list[str]) -> str:
        if not themes:
            return "कोणते specific recurring themes नाहीत."
        labels = [self.get_theme_label(t) for t in themes[:5]]
        return f"Recurring emotional themes: {', '.join(labels)}"
