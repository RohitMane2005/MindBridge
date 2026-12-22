package com.mindbridge.marathi.dto.webhook;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Individual message within a WhatsApp webhook payload.
 * Supports text, audio, interactive (button/list replies), and image types.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WhatsAppMessage {

    private String id;
    private String from;   // sender's phone number
    private String timestamp;
    private String type;   // text, audio, interactive, image, etc.

    private TextContent text;
    private AudioContent audio;
    private InteractiveContent interactive;
    private ImageContent image;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TextContent {
        private String body;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AudioContent {
        private String id;         // media ID for download
        @JsonProperty("mime_type")
        private String mimeType;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class InteractiveContent {
        private String type;  // button_reply or list_reply
        @JsonProperty("button_reply")
        private ButtonReply buttonReply;
        @JsonProperty("list_reply")
        private ListReply listReply;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ButtonReply {
        private String id;
        private String title;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ListReply {
        private String id;
        private String title;
        private String description;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ImageContent {
        private String id;
        @JsonProperty("mime_type")
        private String mimeType;
    }
}
