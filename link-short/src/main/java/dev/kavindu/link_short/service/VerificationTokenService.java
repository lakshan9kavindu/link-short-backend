package dev.kavindu.link_short.service;

import dev.kavindu.link_short.entity.User;
import dev.kavindu.link_short.entity.VerificationToken;
import dev.kavindu.link_short.exception.InvalidVerificationTokenException;
import dev.kavindu.link_short.repository.UserRepository;
import dev.kavindu.link_short.repository.VerificationTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class VerificationTokenService {

    private final VerificationTokenRepository verificationTokenRepository;
    private final UserRepository userRepository;
    private final long expirationMillis;

    public VerificationTokenService(
            VerificationTokenRepository verificationTokenRepository,
            UserRepository userRepository,
            @Value("${verification.token.expiration:86400000}") long expirationMillis) {
        this.verificationTokenRepository = verificationTokenRepository;
        this.userRepository = userRepository;
        this.expirationMillis = expirationMillis;
    }

    @Transactional
    public VerificationToken generateToken(User user) {
        // Only the latest token for a user should be valid.
        verificationTokenRepository.deleteAllByUser(user);

        VerificationToken verificationToken = VerificationToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryDate(LocalDateTime.now().plus(Duration.ofMillis(expirationMillis)))
                .used(false)
                .build();

        return verificationTokenRepository.save(verificationToken);
    }

    @Transactional(readOnly = true)
    public VerificationToken validateToken(String token) {
        if (token == null || token.isBlank()) {
            throw new InvalidVerificationTokenException("Verification token is required");
        }

        VerificationToken verificationToken = verificationTokenRepository.findByToken(token.trim())
                .orElseThrow(() -> new InvalidVerificationTokenException("Invalid verification token"));

        if (verificationToken.isUsed()) {
            throw new InvalidVerificationTokenException("Verification token has already been used");
        }

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new InvalidVerificationTokenException("Verification token has expired");
        }

        return verificationToken;
    }

    @Transactional
    public User verifyToken(String token) {
        VerificationToken verificationToken = validateToken(token);

        verificationToken.setUsed(true);
        User user = verificationToken.getUser();
        user.setVerified(true);

        verificationTokenRepository.save(verificationToken);
        userRepository.save(user);

        return user;
    }

}
