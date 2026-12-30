package dev.kavindu.link_short.service;

import dev.kavindu.link_short.entity.User;
import dev.kavindu.link_short.entity.VerificationToken;
import dev.kavindu.link_short.exception.EmailAlreadyExistsException;
import dev.kavindu.link_short.exception.EmailNotVerifiedException;
import dev.kavindu.link_short.exception.InvalidCredentialsException;
import dev.kavindu.link_short.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationTokenService verificationTokenService;
    private final EmailService emailService;

    @Transactional
    public User register(String email, String password, String name) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException("Email is already registered");
        }

        User user = User.builder()
                .email(normalizedEmail)
                .password(passwordEncoder.encode(password))
                .name(name.trim())
                .isVerified(false)
                .build();

        User savedUser = userRepository.save(user);
        VerificationToken verificationToken = verificationTokenService.generateToken(savedUser);
        emailService.sendVerificationEmail(savedUser.getEmail(), savedUser.getName(), verificationToken.getToken());

        return savedUser;
    }

    @Transactional(readOnly = true)
    public User authenticate(String email, String password) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        if (!user.isVerified()) {
            throw new EmailNotVerifiedException("Please verify your email address before logging in");
        }

        return user;
    }

}
