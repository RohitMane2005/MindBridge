from fastapi import APIRouter
from models.request_models import AIProcessRequest
from models.response_models import AIProcessResponse
from services.safety_service import SafetyService
from services.whisper_service import WhisperService
from services.prompt_builder import PromptBuilder
from services.llm_service import LLMService
from services.response_filter import ResponseFilter
from services.tts_service import TTSService
import logging

logger = logging.getLogger(__name__)
router = APIRouter()

# Initialize services
safety_service = SafetyService()
whisper_service = WhisperService()
prompt_builder = PromptBuilder()
llm_service = LLMService()
response_filter = ResponseFilter()
tts_service = TTSService()


@router.post("/process", response_model=AIProcessResponse)
async def process_message(request: AIProcessRequest) -> AIProcessResponse:
    """
    Main AI processing pipeline.
    Flow: Voice transcription → Safety check → Context enrichment →
          Prompt build → LLM call → Response filter → Return
    """
    logger.info(f"Processing message for user: {request.user_id}, type: {request.input_type}")

    message_text = request.message
    transcribed_text = None

    # ── Step 1: Voice transcription (if voice note) ──
    if request.input_type == "voice" and request.message.startswith("[VOICE:"):
        audio_b64 = request.message[7:-1]  # Extract base64 audio
        transcribed = whisper_service.transcribe(audio_b64)
        if transcribed:
            message_text = transcribed
            transcribed_text = transcribed
            logger.info(f"Transcribed voice: {transcribed[:100]}...")
        else:
            return AIProcessResponse(
                response="Voice note समजलं नाही. कृपया पुन्हा पाठवा किंवा text मध्ये लिहा. 🎤",
                crisis_detected=False,
            )

    # ── Step 2: Safety check (RUNS FIRST — before any LLM call) ──
    safety_result = safety_service.check(message_text)

    if safety_result["is_crisis"]:
        logger.warning(
            f"CRISIS DETECTED — user: {request.user_id}, "
            f"severity: {safety_result['severity']}, "
            f"patterns: {safety_result['matched_patterns']}"
        )
        crisis_response = safety_service.get_crisis_response(safety_result["severity"])
        return AIProcessResponse(
            response=crisis_response,
            crisis_detected=True,
            crisis_level=safety_result["severity"],
            themes_detected=["crisis"],
            transcribed_text=transcribed_text,
        )

    # ── Step 3: Build prompt with context ──
    full_prompt = prompt_builder.build(
        message=message_text,
        language_pref=request.language_pref,
        mood_history=request.mood_history,
        emotional_themes=request.emotional_themes,
        conversation_history=request.conversation_history,
        has_crisis_history=request.has_crisis_history,
    )

    # ── Step 4: LLM call ──
    ai_response = llm_service.generate(full_prompt)
    if not ai_response:
        return AIProcessResponse(
            response="माफ करा, सध्या मला respond करता येत नाहीये. थोड्या वेळाने पुन्हा बोला. 🙏",
            crisis_detected=False,
        )

    # ── Step 5: Response safety filter ──
    filtered_response = response_filter.filter(ai_response)

    # ── Step 6: Theme extraction ──
    themes = llm_service.extract_themes(message_text)

    # ── Step 7: TTS (generate voice response) ──
    audio_b64 = None
    if request.input_type == "voice":
        audio_b64 = tts_service.synthesize(filtered_response)

    return AIProcessResponse(
        response=filtered_response,
        crisis_detected=False,
        themes_detected=themes,
        audio_response_base64=audio_b64,
        transcribed_text=transcribed_text,
    )
