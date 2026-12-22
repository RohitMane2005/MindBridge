package com.mindbridge.marathi.dto.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * Response payload received from FastAPI AI service.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AIProcessResponse {

    private String response;

    @JsonProperty("crisis_detected")
    private boolean crisisDetected;

    @JsonProperty("crisis_level")
    private String crisisLevel;  // null, "low", "medium", "high"

    @JsonProperty("themes_detected")
    private List<String> themesDetected;

    @JsonProperty("audio_response_base64")
    private String audioResponseBase64;  // TTS audio response (base64 encoded)

    @JsonProperty("transcribed_text")
    private String transcribedText;  // Original text if voice was transcribed
}
