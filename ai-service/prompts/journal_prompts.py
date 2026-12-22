"""
Curated Marathi journal prompts organized by emotional theme.
Used for the daily AI-guided journaling feature.
"""

JOURNAL_PROMPTS = {
    "stress": [
        "आज तुला कोणती गोष्ट सर्वात जास्त disturb केली?",
        "तुझ्या मनातला सर्वात मोठा दबाव कोणता आहे?",
        "सध्या तुला सर्वात जास्त कशाची काळजी वाटतेय?",
        "तुझ्या stress चं एक कारण सांगशील?",
        "आज तू कशामुळे सर्वात जास्त tired वाटलास?",
    ],
    "gratitude": [
        "आज तुला कशाबद्दल grateful वाटतंय?",
        "आज कोणत्या गोष्टीने तुला बरं वाटवलं?",
        "तुझ्या आयुष्यातली एक गोष्ट जी तुला happy करते?",
        "आज कोणत्या व्यक्तीने तुला smile आणली?",
        "एक छोटी गोष्ट जी आज चांगली झाली?",
    ],
    "self_care": [
        "आज तू स्वतःसाठी काय केलंस?",
        "तुला स्वतःचे कौतुक कशासाठी करावं वाटतं?",
        "तुला relax व्हायला काय आवडतं?",
        "आज तू स्वतःला एक गोष्ट सांगशील तर काय सांगशील?",
        "तुझ्या body ला आज काय हवं आहे — rest, movement, food?",
    ],
    "reflection": [
        "तुझ्या मनात सध्या कोणता विचार सतत येतोय?",
        "आज तू कोणता decision घेतलास जो कठीण होता?",
        "तुझ्या आयुष्यात सध्या काय बदलायला हवं असं तुला वाटतं?",
        "आज तू कोणती चूक केलीस जी तुला शिकवून गेली?",
        "एक वर्षानंतर तू कुठे असशील असं तुला वाटतं?",
    ],
    "connection": [
        "आज कोणत्या व्यक्तीने तुला बरं वाटवलं?",
        "तू कोणाशी तरी मनमोकळं बोलायला हवं असं तुला वाटतं का?",
        "तुझ्या आयुष्यातली सर्वात important व्यक्ती कोण — आणि का?",
        "कोणाचा phone आला तर तुला खूप बरं वाटेल?",
        "तुला कोणाची सर्वात जास्त आठवण येतेय?",
    ],
    "fear": [
        "तुला सध्या कशाची सर्वात जास्त भीती वाटते?",
        "तू कोणती गोष्ट avoid करतोयस — आणि का?",
        "तुझ्या future बद्दल तुला काय वाटतं?",
        "एक गोष्ट जी तुला करायची आहे पण भीती वाटते?",
        "तुझी सर्वात मोठी insecurity कोणती आहे?",
    ],
    "family": [
        "तुझ्या family मध्ये सध्या काय चालू आहे?",
        "घरच्यांकडून तुला कशाचा सर्वात जास्त pressure वाटतो?",
        "तू तुझ्या parents ला एक गोष्ट सांगू शकलास तर काय सांगशील?",
        "तुझ्या family मधल्या कोणत्या relationship बद्दल तू विचार करतोयस?",
        "घरच्यांच्या अपेक्षा आणि तुझी स्वप्ने — यात gap आहे का?",
    ],
    "joy": [
        "आज तुला कोणत्या गोष्टीने हसवलं?",
        "तुझ्या आयुष्यातला सर्वात happy moment कोणता?",
        "तुला कोणती activity करताना time fly होतो?",
        "एक गोष्ट जी तुला नेहमी energetic करते?",
        "तुझ्या childhood ची एक आठवण जी तुला smile आणते?",
    ],
}


def get_random_prompt(theme: str | None = None) -> tuple[str, str]:
    """
    Returns a random journal prompt and its theme.
    If theme is provided, picks from that category.
    Otherwise, picks randomly from all themes.
    """
    import random

    if theme and theme in JOURNAL_PROMPTS:
        prompts = JOURNAL_PROMPTS[theme]
        return random.choice(prompts), theme

    # Pick random theme and prompt
    random_theme = random.choice(list(JOURNAL_PROMPTS.keys()))
    prompts = JOURNAL_PROMPTS[random_theme]
    return random.choice(prompts), random_theme


def get_all_prompts() -> list[dict]:
    """Returns all prompts with their themes as a flat list."""
    result = []
    for theme, prompts in JOURNAL_PROMPTS.items():
        for prompt in prompts:
            result.append({"prompt": prompt, "theme": theme})
    return result
