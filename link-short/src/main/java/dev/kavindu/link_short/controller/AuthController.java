package dev.kavindu.link_short.controller;

import dev.kavindu.link_short.dto.ForgotPasswordRequest;
import dev.kavindu.link_short.dto.LoginRequest;
import dev.kavindu.link_short.dto.LoginResponse;
import dev.kavindu.link_short.dto.MessageResponse;
import dev.kavindu.link_short.dto.RegisterRequest;
import dev.kavindu.link_short.dto.RegisterResponse;
import dev.kavindu.link_short.dto.ResetPasswordRequest;
import dev.kavindu.link_short.entity.User;
import dev.kavindu.link_short.service.JwtService;
import dev.kavindu.link_short.service.PasswordResetTokenService;
import dev.kavindu.link_short.service.UserService;
import dev.kavindu.link_short.service.VerificationTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User registration, email verification and authentication endpoints")
public class AuthController {

    private final UserService userService;
    private final VerificationTokenService verificationTokenService;
    private final PasswordResetTokenService passwordResetTokenService;
    private final JwtService jwtService;

    @Operation(
            summary = "Register a new user",
            description = "Creates a new unverified user account with a BCrypt-hashed password."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User registered successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RegisterResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation failed"),
            @ApiResponse(responseCode = "409", description = "Email is already registered")
    })
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request.getEmail(), request.getPassword(), request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(RegisterResponse.from(user));
    }

    @Operation(
            summary = "Verify email address",
            description = "Validates the verification token, marks it as used and verifies the user's email address."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Email verified successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MessageResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Missing, invalid, already used or expired verification token")
    })
    @GetMapping("/verify")
    public ResponseEntity<MessageResponse> verifyEmail(
            @Parameter(description = "Verification token sent to the user's email", required = true)
            @RequestParam String token) {
        verificationTokenService.verifyToken(token);
        return ResponseEntity.ok(new MessageResponse("Email verified successfully"));
    }

    @Operation(
            summary = "Log in and receive a JWT",
            description = "Authenticates a verified user with email and password and returns a JWT access token."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Login successful",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = LoginResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation failed"),
            @ApiResponse(responseCode = "401", description = "Invalid email or password"),
            @ApiResponse(responseCode = "403", description = "Email address has not been verified")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.authenticate(request.getEmail(), request.getPassword());
        String token = jwtService.generateToken(user.getEmail());
        return ResponseEntity.ok(LoginResponse.of(token, jwtService.getExpirationMillis(), user));
    }

    @Operation(
            summary = "Request a password reset",
            description = "Sends a password reset link to the given email address if an account exists. "
                    + "Always returns the same response so account existence is not revealed."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Reset request processed",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MessageResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request body or validation failed"),
            @ApiResponse(responseCode = "500", description = "Failed to send the password reset email")
    })
    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        userService.requestPasswordReset(request.getEmail());
        return ResponseEntity.ok(new MessageResponse(
                "If an account with that email exists, a password reset link has been sent"));
    }

    @Operation(
            summary = "Reset password using a reset token",
            description = "Validates the password reset token, updates the user's password with a BCrypt hash "
                    + "and marks the token as used."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Password reset successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MessageResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request body, validation failed, or missing/invalid/used/expired reset token")
    })
    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetTokenService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(new MessageResponse("Password reset successfully"));
    }

}
