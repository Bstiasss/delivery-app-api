package com.deliveryapp.backend.user.repository;

import com.deliveryapp.backend.user.model.PasswordResetToken;
import com.deliveryapp.backend.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUser(User user);
}