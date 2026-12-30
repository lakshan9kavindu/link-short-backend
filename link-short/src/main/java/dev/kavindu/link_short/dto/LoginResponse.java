package dev.kavindu.link_short.dto;

import dev.kavindu.link_short.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Login response payload")
public record LoginResponse(
        @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiJ9...")
        String token,
        @Schema(description = "Authorization scheme to use in the Authorization header", example = "Bearer")
        String tokenType,
        @Schema(description = "Token lifetime in milliseconds", example = "86400000")
        long expiresIn,
        @Schema(description = "Authenticated user information")
        UserResponse user
) {

    public static LoginResponse of(String token, long expiresIn, User user) {
        return new LoginResponse(token, "Bearer", expiresIn, UserResponse.from(user));
    }

}
