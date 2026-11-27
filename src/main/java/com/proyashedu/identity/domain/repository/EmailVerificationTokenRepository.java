package com.proyashedu.identity.domain.repository;

import com.proyashedu.identity.domain.model.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {
    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);
    List<EmailVerificationToken> findAllByUserId(UUID userId);
    boolean existsByTokenHash(String tokenHash);
    List<EmailVerificationToken>findAllByUserIdAndUsedAtIsNull(UUID userId);

}
