"""
Prompt Builder — Assembles the full prompt with system instructions,
cultural context, user history, and current message.
"""

import logging
from prompts.system_prompt import get_system_prompt
from models.request_models import MoodHistoryItem, ConversationTurn

logger = logging.getLogger(__name__)


class PromptBuilder:
    def build(
        self,
        message: str,
        language_pref: str = "marathi",
        mood_history: list[MoodHistoryItem] = None,
        emotional_themes: list[str] = None,
        conversation_history: list[ConversationTurn] = None,
        has_crisis_history: bool = False,
    ) -> list[dict]:
        """
        Build the full message array for the LLM API call.
        Returns: list of {role, content} dicts.
        """
        messages = []

        # ── System prompt ──
        system_prompt = get_system_prompt(has_crisis_history)

        # ── Add user context to system prompt ──
        context_block = self._build_context(
            language_pref, mood_history, emotional_themes
        )
        if context_block:
            system_prompt += f"\n\n═══ User Context ═══\n{context_block}"

        messages.append({"role": "system", "content": system_prompt})

        # ── Conversation history ──
        if conversation_history:
            for turn in conversation_history[-10:]:  # Last 10 turns
                messages.append({
                    "role": turn.role,
                    "content": turn.content,
                })

        # ── Current message ──
        messages.append({"role": "user", "content": message})

        logger.debug(f"Prompt built: {len(messages)} messages")
        return messages

    def _build_context(
        self,
        language_pref: str,
        mood_history: list[MoodHistoryItem] | None,
        emotional_themes: list[str] | None,
    ) -> str:
        """Build context string from user data."""
        parts = []

        # Language preference
        lang_map = {
            "marathi": "User prefers pure Marathi",
            "hinglish": "User prefers Hinglish (Marathi + English mix)",
            "mixed": "User mixes Marathi, Hindi, and English freely",
        }
        parts.append(f"भाषा: {lang_map.get(language_pref, 'Marathi')}")

        # Mood history
        if mood_history:
            recent = mood_history[:3]
            mood_str = ", ".join(
                [f"mood={m.mood_score}/5, stress={m.stress_level}/5" for m in recent]
            )
            parts.append(f"Recent mood: {mood_str}")

            # Compute trend
            if len(mood_history) >= 3:
                avg_mood = sum(m.mood_score for m in recent) / len(recent)
                avg_stress = sum(m.stress_level for m in recent) / len(recent)
                if avg_mood <= 2:
                    parts.append("⚠️ User ला सलग काही दिवस low mood आहे")
                if avg_stress >= 4:
                    parts.append("⚠️ User चा stress level consistently high आहे")

        # Emotional themes
        if emotional_themes:
            parts.append(f"Recurring themes: {', '.join(emotional_themes[:5])}")

        return "\n".join(parts) if parts else ""
