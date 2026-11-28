package com.proyashedu.identity.application.service;
import com.proyashedu.identity.domain.model.EmailVerificationToken;
import com.proyashedu.identity.domain.model.User;
import com.proyashedu.identity.domain.model.enums.AccountStatus;
import com.proyashedu.identity.domain.repository.EmailVerificationTokenRepository;
import com.proyashedu.identity.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Service
public class EmailVerificationService {

    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder base64Encoder = Base64.getUrlEncoder().withoutPadding();
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final UserRepository userRepository;
    public EmailVerificationService(
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            UserRepository userRepository
    ) {
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.userRepository = userRepository;
    }

    public  String generateRawToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return base64Encoder
                .encodeToString(randomBytes);
    }

    public String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available", exception
            );
        }
    }

    @Transactional
    public void verifyEmail(String rawToken) {

        // Hash the raw token
        String tokenHash = hashToken(rawToken);

        // Find the verification token
        EmailVerificationToken verificationToken =
                emailVerificationTokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Invalid verification token"
                        ));

        // Check whether token was already used
        if (verificationToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "Verification token has already been used"
            );
        }

        // Check token expiration
        if (!verificationToken.getExpiresAt().isAfter(Instant.now())) {
            throw new IllegalArgumentException(
                    "Verification token has expired"
            );
        }

        User user = verificationToken.getUser();

        // Check account status
        if (user.getStatus() != AccountStatus.PENDING_VERIFICATION
                || user.isEmailVerified()) {
            throw new IllegalArgumentException(
                    "Account is already verified or cannot be activated"
            );
        }

        // Mark token as used
        verificationToken.setUsedAt(Instant.now());

        // Activate user account
        user.setEmailVerified(true);
        user.setStatus(AccountStatus.ACTIVE);

        // Save changes
        emailVerificationTokenRepository.save(verificationToken);
        userRepository.save(user);
    }

}
