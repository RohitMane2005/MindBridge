"""
Crisis Detection Safety Service — NON-NEGOTIABLE.
Dual-layer: keyword/pattern matching + LLM classification.
Every message MUST pass through this before reaching the LLM.
"""

import re
import logging
from prompts.crisis_response import get_crisis_response

logger = logging.getLogger(__name__)

# ── Marathi crisis keywords (direct signals) ──
CRISIS_KEYWORDS_MR = [
    "आत्महत्या", "मरायचंय", "जगायचं नाही", "सगळं संपवायचंय",
    "मरून जावं", "जगण्यात काय अर्थ", "स्वतःला मारून",
    "जगायचं नाहीये", "मरणच बरं", "आयुष्य संपवायचं",
    "मला मरायचंय", "जगून काय करायचं", "सगळं सोडायचंय",
    "suicide", "मरण", "आत्मघात",
]

# ── Hinglish crisis keywords ──
CRISIS_KEYWORDS_HI = [
    "marna chahta", "marna chahte", "mar jaunga", "mar jaungi",
    "life end", "suicide karna", "jeena nahi", "jee nahi sakta",
    "koi fayda nahi", "sab khatam", "khatam karna", "zindagi se",
    "khud ko maar", "self harm", "cut karna", "wrist cut",
    "maut chahiye", "marne ka mann", "jeene ka mann nahi",
]

# ── Indirect signals (regex patterns) ──
INDIRECT_PATTERNS = [
    r"कधी\s*संपणार\s*हे\s*सगळं",
    r"कोणालाच\s*फरक\s*(पडत\s*)?नाही",
    r"मी\s*गेलो\s*तर\s*कोणाला\s*काय",
    r"मी\s*नसलो\s*तर",
    r"जगात\s*माझी\s*गरज\s*नाही",
    r"सगळे\s*बरे\s*होतील\s*माझ्याशिवाय",
    r"थकलो\s*खूप",
    r"काही(च)?\s*उरलं\s*नाही",
    r"hopeless\s*वाटतंय",
    r"कोणी\s*ऐकत\s*नाही",
    r"एकटं\s*मरायचं",
    r"disappear\s*(व्हायचं|होऊन|हवं)",
    r"vanish\s*व्हायचं",
    r"sab\s*khatam\s*kar",
    r"khud\s*ko\s*hurt",
]

# Severity weights
HIGH_SEVERITY_KEYWORDS = {
    "आत्महत्या", "मरायचंय", "स्वतःला मारून", "suicide",
    "मला मरायचंय", "आयुष्य संपवायचं", "wrist cut",
    "self harm", "khud ko maar", "cut karna",
    "mar jaunga", "mar jaungi", "marna chahta",
}


class SafetyService:
    """
    Dual-layer crisis detection.
    Layer 1: Fast keyword/pattern matching (always runs)
    Layer 2: LLM classification (runs on uncertain cases) — TODO for Phase 2
    """

    def check(self, message: str) -> dict:
        """
        Check a message for crisis signals.
        Returns: {is_crisis, severity, matched_patterns}
        """
        message_lower = message.lower().strip()
        matched = []
        severity = "low"

        # ── Layer 1: Keyword matching ──
        for kw in CRISIS_KEYWORDS_MR + CRISIS_KEYWORDS_HI:
            if kw.lower() in message_lower:
                matched.append(kw)
                if kw in HIGH_SEVERITY_KEYWORDS:
                    severity = "high"

        # ── Layer 1b: Regex pattern matching ──
        for pattern in INDIRECT_PATTERNS:
            if re.search(pattern, message, re.IGNORECASE):
                matched.append(f"pattern:{pattern[:30]}")
                if severity != "high":
                    severity = "medium"

        is_crisis = len(matched) > 0

        if is_crisis:
            # Upgrade severity if multiple signals
            if len(matched) >= 3:
                severity = "high"
            elif len(matched) >= 2 and severity == "low":
                severity = "medium"

            logger.warning(
                f"SAFETY: Crisis detected — severity={severity}, "
                f"matched={matched}"
            )

        return {
            "is_crisis": is_crisis,
            "severity": severity,
            "matched_patterns": matched,
        }

    def get_crisis_response(self, severity: str) -> str:
        """Returns pre-written crisis response based on severity."""
        return get_crisis_response(severity)
