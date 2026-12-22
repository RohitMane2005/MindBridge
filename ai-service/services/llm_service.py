"""
LLM Service — GPT-4o primary + Claude fallback.
Handles chat completion and theme extraction.
"""

import logging
from openai import OpenAI
from anthropic import Anthropic
from config import get_settings

logger = logging.getLogger(__name__)


class LLMService:
    def __init__(self):
        settings = get_settings()
        self.openai_client = (
            OpenAI(api_key=settings.openai_api_key) if settings.openai_api_key else None
        )
        self.anthropic_client = (
            Anthropic(api_key=settings.anthropic_api_key) if settings.anthropic_api_key else None
        )
        self.settings = settings

    def generate(self, messages: list[dict]) -> str | None:
        """
        Generate response using GPT-4o (primary) with Claude fallback.
        """
        # Try GPT-4o first
        response = self._call_openai(messages)
        if response:
            return response

        # Fallback to Claude
        logger.warning("GPT-4o failed — falling back to Claude")
        response = self._call_anthropic(messages)
        if response:
            return response

        logger.error("Both LLM providers failed")
        return None

    def extract_themes(self, message: str) -> list[str]:
        """
        Extract emotional themes from a message using a lightweight LLM call.
        """
        theme_prompt = [
            {
                "role": "system",
                "content": (
                    "Extract emotional themes from the user message. "
                    "Return ONLY a comma-separated list from these categories: "
                    "exam_pressure, career_anxiety, loneliness, family_pressure, "
                    "relationship_stress, burnout, identity_confusion, financial_stress, "
                    "self_doubt, health_anxiety, social_anxiety, grief. "
                    "If no clear theme, return 'general'. "
                    "Example: exam_pressure, family_pressure"
                ),
            },
            {"role": "user", "content": message},
        ]

        try:
            if self.openai_client:
                response = self.openai_client.chat.completions.create(
                    model="gpt-4o-mini",
                    messages=theme_prompt,
                    max_tokens=50,
                    temperature=0.3,
                )
                text = response.choices[0].message.content.strip()
                themes = [t.strip() for t in text.split(",") if t.strip()]
                return themes[:5]
        except Exception as e:
            logger.error(f"Theme extraction failed: {e}")

        return []

    def _call_openai(self, messages: list[dict]) -> str | None:
        if not self.openai_client:
            return None

        try:
            response = self.openai_client.chat.completions.create(
                model=self.settings.primary_model,
                messages=messages,
                max_tokens=self.settings.max_tokens,
                temperature=self.settings.temperature,
            )
            text = response.choices[0].message.content.strip()
            logger.info(f"GPT-4o response: {text[:100]}...")
            return text
        except Exception as e:
            logger.error(f"OpenAI API call failed: {e}")
            return None

    def _call_anthropic(self, messages: list[dict]) -> str | None:
        if not self.anthropic_client:
            return None

        try:
            # Convert OpenAI format to Anthropic format
            system_msg = ""
            user_messages = []
            for msg in messages:
                if msg["role"] == "system":
                    system_msg += msg["content"] + "\n"
                else:
                    user_messages.append(msg)

            response = self.anthropic_client.messages.create(
                model=self.settings.fallback_model,
                max_tokens=self.settings.max_tokens,
                system=system_msg,
                messages=user_messages,
            )
            text = response.content[0].text.strip()
            logger.info(f"Claude response: {text[:100]}...")
            return text
        except Exception as e:
            logger.error(f"Anthropic API call failed: {e}")
            return None
