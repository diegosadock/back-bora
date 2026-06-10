package com.studyrats.infrastructure.security.token;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.studyrats.domain.model.user.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccessTokenService {

    private final InMemoryAccessTokenStore tokenStore;

    @Value("${security.access-token.expiration-minutes:15}")
    private long expirationMinutes;

    private final SecureRandom secureRandom = new SecureRandom();

    public AccessTokenData generateToken(User user) {
        String token = generateRandomToken();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(expirationMinutes);

        AccessTokenData tokenData = AccessTokenData.builder()
                .token(token)
                .userId(user.getId())
                .userPublicId(user.getPublicId().toString())
                .email(user.getEmail())
                .expiresAt(expiresAt)
                .build();

        tokenStore.store(tokenData);

        return tokenData;
    }

    private String generateRandomToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}
