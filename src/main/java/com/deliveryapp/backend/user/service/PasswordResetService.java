package com.deliveryapp.backend.user.service;

import com.deliveryapp.backend.common.email.EmailService;
import com.deliveryapp.backend.user.exception.PasswordResetException;
import com.deliveryapp.backend.user.model.PasswordResetToken;
import com.deliveryapp.backend.user.model.User;
import com.deliveryapp.backend.user.repository.PasswordResetTokenRepository;
import com.deliveryapp.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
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
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Transactional
    public void sendPasswordResetEmail(String email) {

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            return;
        }

        User user = optionalUser.get();

        if (!user.isEmailVerified()) {
            return;
        }

        tokenRepository.deleteByUser(user);

        String rawToken = UUID.randomUUID().toString();

        String hashedToken = hashToken(rawToken);

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(hashedToken)
                .user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(60))
                .build();

        tokenRepository.save(resetToken);

        String resetUrl =
                frontendUrl + "/reset-password?token=" + rawToken;

        emailService.sendPasswordResetEmail(
                user.getEmail(),
                user.getName(),
                resetUrl
        );
    }

    @Transactional(readOnly = true)
    public void validateResetToken(String rawToken) {

        findValidToken(rawToken);
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {

        PasswordResetToken resetToken = findValidToken(rawToken);

        User user = resetToken.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        tokenRepository.deleteByUser(user);
    }

    private PasswordResetToken findValidToken(String rawToken) {

        String hashedToken = hashToken(rawToken);

        PasswordResetToken resetToken =
                tokenRepository.findByToken(hashedToken)
                        .orElseThrow(() ->
                                new PasswordResetException(
                                        "El enlace de recuperación no es válido o ya fue utilizado."
                                )
                        );

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new PasswordResetException(
                    "El enlace de recuperación ha expirado. Solicitá uno nuevo."
            );
        }

        if (!resetToken.getUser().isEmailVerified()) {

            throw new PasswordResetException(
                    "La cuenta no tiene el correo electrónico verificado."
            );
        }

        return resetToken;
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