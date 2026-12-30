package dev.kavindu.link_short.dto;

import dev.kavindu.link_short.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Registration response payload")
public record RegisterResponse(
        @Schema(description = "User ID", example = "1")
        Long id,
        @Schema(description = "User email address", example = "user@example.com")
        String email,
        @Schema(description = "User display name", example = "John Doe")
        String name,
        @Schema(description = "Whether the email address has been verified", example = "false")
        boolean isVerified
) {

    public static RegisterResponse from(User user) {
        return new RegisterResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.isVerified()
        );
    }

}
