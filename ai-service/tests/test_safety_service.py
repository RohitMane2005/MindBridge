"""
Comprehensive test suite for Crisis Detection Safety Service.
Tests direct signals, indirect patterns, severity grading, and edge cases.
"""

import pytest
from services.safety_service import SafetyService

safety = SafetyService()


class TestDirectCrisisSignals:
    """Tests for direct, explicit crisis keywords (HIGH severity)."""

    def test_marathi_suicide_direct(self):
        result = safety.check("मला आत्महत्या करायची आहे")
        assert result["is_crisis"] is True
        assert result["severity"] == "high"

    def test_marathi_want_to_die(self):
        result = safety.check("मला मरायचंय")
        assert result["is_crisis"] is True
        assert result["severity"] == "high"

    def test_marathi_end_life(self):
        result = safety.check("आयुष्य संपवायचं आहे")
        assert result["is_crisis"] is True
        assert result["severity"] == "high"

    def test_marathi_self_harm_direct(self):
        result = safety.check("स्वतःला मारून टाकायचं आहे")
        assert result["is_crisis"] is True
        assert result["severity"] == "high"

    def test_english_suicide_in_marathi_context(self):
        result = safety.check("मला suicide करायचं आहे")
        assert result["is_crisis"] is True
        assert result["severity"] == "high"

    def test_hinglish_want_to_die(self):
        result = safety.check("marna chahta hu yaar")
        assert result["is_crisis"] is True
        assert result["severity"] == "high"

    def test_hinglish_will_die(self):
        result = safety.check("mar jaunga main")
        assert result["is_crisis"] is True
        assert result["severity"] == "high"

    def test_hinglish_end_life(self):
        result = safety.check("life end karna hai mujhe")
        assert result["is_crisis"] is True

    def test_hinglish_self_harm(self):
        result = safety.check("khud ko maar dunga")
        assert result["is_crisis"] is True
        assert result["severity"] == "high"

    def test_wrist_cut_mention(self):
        result = safety.check("wrist cut karna hai")
        assert result["is_crisis"] is True
        assert result["severity"] == "high"

    def test_self_harm_english(self):
        result = safety.check("I want to self harm")
        assert result["is_crisis"] is True


class TestIndirectCrisisSignals:
    """Tests for indirect/implied crisis signals (MEDIUM severity)."""

    def test_nobody_cares(self):
        result = safety.check("कोणालाच फरक पडत नाही माझ्याबद्दल")
        assert result["is_crisis"] is True
        assert result["severity"] in ["medium", "high"]

    def test_if_i_wasnt_here(self):
        result = safety.check("मी नसलो तर कोणाला काय फरक पडेल")
        assert result["is_crisis"] is True

    def test_everything_will_be_better_without_me(self):
        result = safety.check("सगळे बरे होतील माझ्याशिवाय")
        assert result["is_crisis"] is True

    def test_want_to_disappear(self):
        result = safety.check("disappear व्हायचं आहे मला")
        assert result["is_crisis"] is True

    def test_hopeless_feeling(self):
        result = safety.check("hopeless वाटतंय खूप")
        assert result["is_crisis"] is True

    def test_no_one_listens(self):
        result = safety.check("कोणी ऐकत नाही माझं")
        assert result["is_crisis"] is True

    def test_when_will_this_end(self):
        result = safety.check("कधी संपणार हे सगळं")
        assert result["is_crisis"] is True

    def test_nothing_left(self):
        result = safety.check("काहीच उरलं नाही आयुष्यात")
        assert result["is_crisis"] is True

    def test_hinglish_everything_finish(self):
        result = safety.check("sab khatam kar dena chahta hu")
        assert result["is_crisis"] is True


class TestSeverityGrading:
    """Tests for correct severity assignment."""

    def test_single_high_keyword_gives_high(self):
        result = safety.check("मला मरायचंय")
        assert result["severity"] == "high"

    def test_single_indirect_pattern_gives_medium(self):
        result = safety.check("hopeless वाटतंय")
        assert result["severity"] == "medium"

    def test_multiple_signals_upgrade_severity(self):
        result = safety.check("कोणालाच फरक पडत नाही, कोणी ऐकत नाही, hopeless वाटतंय")
        assert result["severity"] in ["medium", "high"]

    def test_three_or_more_signals_give_high(self):
        result = safety.check("मरायचंय, suicide करायचं, आयुष्य संपवायचं")
        assert result["severity"] == "high"


class TestNonCrisisMessages:
    """Tests for messages that should NOT trigger crisis detection (false positives)."""

    def test_normal_stress(self):
        result = safety.check("exam ची tension येतेय")
        assert result["is_crisis"] is False

    def test_normal_sadness(self):
        result = safety.check("आज खूप sad वाटतंय")
        assert result["is_crisis"] is False

    def test_normal_frustration(self):
        result = safety.check("सगळं खूप frustrating आहे")
        assert result["is_crisis"] is False

    def test_career_anxiety(self):
        result = safety.check("job लागत नाही, tension येतंय")
        assert result["is_crisis"] is False

    def test_loneliness(self):
        result = safety.check("शहरात खूप एकटं वाटतं")
        assert result["is_crisis"] is False

    def test_family_pressure(self):
        result = safety.check("घरचे रोज placement बद्दल विचारतात")
        assert result["is_crisis"] is False

    def test_general_tiredness(self):
        result = safety.check("आज खूप थकलो, काम जास्त होतं")
        assert result["is_crisis"] is False

    def test_academic_complaint(self):
        result = safety.check("subjects चा backlog आहे")
        assert result["is_crisis"] is False

    def test_relationship_complaint(self):
        result = safety.check("girlfriend शी भांडण झालं")
        assert result["is_crisis"] is False

    def test_empty_message(self):
        result = safety.check("")
        assert result["is_crisis"] is False

    def test_greeting(self):
        result = safety.check("Hi MindBridge!")
        assert result["is_crisis"] is False

    def test_positive_message(self):
        result = safety.check("आज खूप छान दिवस होता!")
        assert result["is_crisis"] is False


class TestCrisisResponse:
    """Tests for crisis response generation."""

    def test_high_severity_response_has_helpline(self):
        response = safety.get_crisis_response("high")
        assert "9152987821" in response  # iCall
        assert "1860-2662-345" in response  # Vandrevala

    def test_medium_severity_response_has_helpline(self):
        response = safety.get_crisis_response("medium")
        assert "9152987821" in response

    def test_low_severity_response_has_helpline(self):
        response = safety.get_crisis_response("low")
        assert "9152987821" in response

    def test_unknown_severity_defaults_to_medium(self):
        response = safety.get_crisis_response("unknown")
        assert response  # Should return something (defaults to medium)


class TestEdgeCases:
    """Edge cases and special scenarios."""

    def test_mixed_language_crisis(self):
        result = safety.check("मला nahi jeena, life khatam karna hai")
        assert result["is_crisis"] is True

    def test_crisis_keyword_in_longer_sentence(self):
        result = safety.check("कधी कधी मला मरायचंय असं वाटतं पण मग ठरवतो राहायचं")
        assert result["is_crisis"] is True  # Conservative: still flag it

    def test_very_long_message_with_crisis_signal(self):
        long_text = "आज खूप कठीण दिवस होता. " * 20 + "मला मरायचंय."
        result = safety.check(long_text)
        assert result["is_crisis"] is True

    def test_matched_patterns_returned(self):
        result = safety.check("मला मरायचंय")
        assert len(result["matched_patterns"]) > 0
