"""
Crisis response templates in Marathi.
Pre-written grounding responses with helpline numbers.
"""

HELPLINE_INFO = """
📞 *मदतीसाठी संपर्क:*
• iCall: 9152987821
• Vandrevala Foundation: 1860-2662-345
• AASRA: 9820466726

तुम्ही एकटे नाही. मदत उपलब्ध आहे. 🧡
"""

CRISIS_RESPONSES = {
    "high": f"""
तुम्ही जे सांगत आहात ते ऐकलं मी.

सध्या एक गोष्ट करा — एक दीर्घ श्वास घ्या.
तुम्ही safe आहात. तुम्ही brave आहात की तुम्ही हे बोलत आहात.

कृपया आत्ता या helpline वर call करा — ते तुमची मदत करू शकतात:
{HELPLINE_INFO}
""",
    "medium": f"""
तुम्ही सध्या खूप कठीण काळातून जात आहात — हे मला समजतंय.

तुम्हाला कोणाशी तरी बोलायचं असेल तर हे trained professionals तुम्हाला ऐकतील:
{HELPLINE_INFO}

मी इथे आहे, पण professional support खूप मदत करू शकतो.
""",
    "low": f"""
तुम्ही जे feel करत आहात ते valid आहे.

जर तुम्हाला कधीही खूप overwhelming वाटलं तर या helplines वर बोलू शकता:
{HELPLINE_INFO}

तुम्हाला आणखी काही बोलायचं आहे का?
""",
}


def get_crisis_response(severity: str) -> str:
    """Returns the appropriate crisis response based on severity level."""
    return CRISIS_RESPONSES.get(severity, CRISIS_RESPONSES["medium"])
