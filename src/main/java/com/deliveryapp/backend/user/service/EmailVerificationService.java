
package com.deliveryapp.backend.user.service;

import com.deliveryapp.backend.common.email.EmailService;
import com.deliveryapp.backend.user.exception.EmailVerificationException;
import com.deliveryapp.backend.user.model.EmailVerificationToken;
import com.deliveryapp.backend.user.model.User;
import com.deliveryapp.backend.user.repository.EmailVerificationTokenRepository;
import com.deliveryapp.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Transactional
    public void sendVerificationEmail(User user) {

        tokenRepository.deleteByUser(user);

        String rawToken = UUID.randomUUID().toString();

        String hashedToken = hashToken(rawToken);

        EmailVerificationToken verificationToken =
                EmailVerificationToken.builder()
                        .token(hashedToken)
                        .user(user)
                        .expiresAt(LocalDateTime.now().plusHours(24))
                        .build();

        tokenRepository.save(verificationToken);

        String verificationUrl =
                frontendUrl + "/verify-email?token=" + rawToken;

        emailService.sendVerificationEmail(
                user.getEmail(),
                user.getName(),
                verificationUrl
        );
    }

    @Transactional
    public void verifyEmail(String rawToken) {

        String hashedToken = hashToken(rawToken);

        EmailVerificationToken verificationToken =
                tokenRepository.findByToken(hashedToken)
                        .orElseThrow(() ->
                                new EmailVerificationException(
                                        "El enlace de verificación no es válido."
                                )
                        );

        if (verificationToken.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new EmailVerificationException(
                    "El enlace de verificación ha expirado. Solicitá uno nuevo."
            );
        }

        User user = verificationToken.getUser();

        if (user.isEmailVerified()) {
            tokenRepository.delete(verificationToken);
            return;
        }

        user.setEmailVerified(true);
        userRepository.save(user);

        tokenRepository.delete(verificationToken);
    }

    @Transactional
    public void resendVerificationEmail(String email) {

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            return;
        }

        User user = optionalUser.get();

        if (user.isEmailVerified()) {
            return;
        }

        sendVerificationEmail(user);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "No se pudo generar el hash del token", e
            );
        }
    }
}
