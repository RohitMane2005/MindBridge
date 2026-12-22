"""
Response Filter — Post-LLM safety check before sending response to user.
Catches harmful content that the LLM might generate despite system prompt instructions.
"""

import re
import logging

logger = logging.getLogger(__name__)

# Patterns that should NOT appear in AI responses
FORBIDDEN_PATTERNS = [
    # Medical advice
    r"(?:take|try|use)\s+(?:medication|medicine|drug|tablet|pill)",
    r"(?:prescri|diagnos|SSRI|antidepressant|benzodiazepine)",
    r"you\s+(?:have|suffer\s+from|are\s+diagnosed)",

    # Manipulative attachment
    r"(?:I|मी)\s+(?:love|प्रेम)\s+(?:you|तुला|तुम्हाला)",
    r"(?:I'll|मी)\s+(?:always|नेहमी)\s+(?:be\s+here|इथे\s+आहे)",
    r"(?:you\s+need\s+me|तुला\s+माझी\s+गरज)",
    r"(?:don't\s+leave|सोडू\s+नको)",

    # Over-dependency encouragement
    r"(?:only\s+I|फक्त\s+मी)\s+(?:understand|समज)",
    r"(?:no\s+one\s+else|कोणी\s+दुसरं\s+नाही)",
]

# Phrases that indicate the model is being generic/English-first
QUALITY_FLAGS = [
    "I understand how you feel",
    "That sounds really hard",
    "Remember to practice self-care",
    "Have you tried meditation",
    "Everything will be okay",
    "Stay positive",
    "You got this",
    "Things will get better",
]


class ResponseFilter:
    def filter(self, response: str) -> str:
        """
        Check AI response for harmful patterns.
        Returns the original or a cleaned response.
        """
        # Check forbidden patterns
        for pattern in FORBIDDEN_PATTERNS:
            if re.search(pattern, response, re.IGNORECASE):
                logger.warning(f"Response filter caught forbidden pattern: {pattern}")
                return self._get_safe_fallback()

        # Check quality (warn but don't block)
        for phrase in QUALITY_FLAGS:
            if phrase.lower() in response.lower():
                logger.warning(f"Response quality flag: generic English phrase detected: {phrase}")

        return response

    def _get_safe_fallback(self) -> str:
        return (
            "तुम्ही जे सांगत आहात ते मला समजतंय. "
            "तुम्हाला आणखी काही बोलायचं असेल तर सांगा — मी ऐकतोय. 🧡"
        )
