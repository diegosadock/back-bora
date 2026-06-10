package com.studyrats.infrastructure.security.token;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.model.auth.RefreshToken;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${security.refresh-token.expiration-days:7}")
    private long expirationDays;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateToken(User user) {
        String rawToken = generateRandomToken();
        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(user.getId())
                .tokenHash(tokenHash)
                .expiresAt(LocalDateTime.now().plusDays(expirationDays))
                .build();

        refreshTokenRepository.save(refreshToken);

        return rawToken; // Retorna o token original para enviar ao cookie
    }

    public Optional<RefreshToken> validateAndGetToken(String rawToken) {
        String tokenHash = hashToken(rawToken);
        
        return refreshTokenRepository.findByTokenHash(tokenHash)
                .filter(RefreshToken::isValid);
    }

    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        
        String tokenHash = hashToken(rawToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            token.revoke();
            refreshTokenRepository.save(token);
        });
    }

    public void markAsUsed(RefreshToken token) {
        token.markAsUsed();
        refreshTokenRepository.save(token);
    }

    private String generateRandomToken() {
        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException("Failed to hash token: Algorithm not found");
        }
    }
}
