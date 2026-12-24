package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken,UUID> {
    List<PasswordResetToken> findAllByUser_Id(UUID userId);
    Optional<PasswordResetToken> findFirstByUser_IdOrderByExpiryTimeDesc(UUID userId);
    Optional<PasswordResetToken> findByUser_IdAndExpiryTimeAfterAndUsedFalse(UUID userId, LocalDateTime currentTime);
}
