package com.proyashedu.identity.domain.repository;

import com.proyashedu.identity.domain.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    List<RefreshToken> findAllByUserId(UUID userId);
    List<RefreshToken> findAllByUserIdAndRevokedAtIsNull(UUID userId);
    boolean existsByTokenHash(String tokenHash);
}
