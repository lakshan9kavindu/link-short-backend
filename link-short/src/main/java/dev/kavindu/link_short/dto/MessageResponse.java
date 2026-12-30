package dev.kavindu.link_short.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Simple message response")
public record MessageResponse(
        @Schema(description = "Human-readable result message", example = "Email verified successfully")
        String message
) {
}
