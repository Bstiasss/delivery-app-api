package com.deliveryapp.backend.user.repository;

import com.deliveryapp.backend.user.model.EmailVerificationToken;
import com.deliveryapp.backend.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    Optional<EmailVerificationToken> findByToken(String token);

    void deleteByUser(User user);
}
