package dev.kavindu.link_short.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Reset password request payload")
public class ResetPasswordRequest {

    @Schema(description = "Password reset token received by email", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    @NotBlank(message = "Reset token is required")
    private String token;

    @Schema(description = "New password (8 to 100 characters)", example = "NewPassword123")
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String newPassword;

}
