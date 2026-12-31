package dev.kavindu.link_short.service;

import dev.kavindu.link_short.entity.PasswordResetToken;
import dev.kavindu.link_short.entity.User;
import dev.kavindu.link_short.exception.InvalidPasswordResetTokenException;
import dev.kavindu.link_short.repository.PasswordResetTokenRepository;
import dev.kavindu.link_short.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetTokenService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final long expirationMillis;

    public PasswordResetTokenService(
            PasswordResetTokenRepository passwordResetTokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${password.reset.token.expiration:3600000}") long expirationMillis) {
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.expirationMillis = expirationMillis;
    }

    @Transactional
    public PasswordResetToken generateToken(User user) {
        // Only the latest reset token for a user should be valid.
        passwordResetTokenRepository.deleteAllByUser(user);

        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryDate(LocalDateTime.now().plus(Duration.ofMillis(expirationMillis)))
                .used(false)
                .build();

        return passwordResetTokenRepository.save(passwordResetToken);
    }

    @Transactional(readOnly = true)
    public PasswordResetToken validateToken(String token) {
        if (token == null || token.isBlank()) {
            throw new InvalidPasswordResetTokenException("Password reset token is required");
        }

        PasswordResetToken passwordResetToken = passwordResetTokenRepository.findByToken(token.trim())
                .orElseThrow(() -> new InvalidPasswordResetTokenException("Invalid password reset token"));

        if (passwordResetToken.isUsed()) {
            throw new InvalidPasswordResetTokenException("Password reset token has already been used");
        }

        if (passwordResetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new InvalidPasswordResetTokenException("Password reset token has expired");
        }

        return passwordResetToken;
    }

    @Transactional
    public User resetPassword(String token, String newPassword) {
        PasswordResetToken passwordResetToken = validateToken(token);

        User user = passwordResetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        passwordResetToken.setUsed(true);
        passwordResetTokenRepository.save(passwordResetToken);

        return user;
    }

}
