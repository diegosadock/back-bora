package com.studyrats.application.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.DuplicatedResourceException;
import com.studyrats.domain.model.auth.RefreshToken;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.infrastructure.security.token.AccessTokenData;
import com.studyrats.infrastructure.security.token.AccessTokenService;
import com.studyrats.infrastructure.security.token.InMemoryAccessTokenStore;
import com.studyrats.infrastructure.security.token.RefreshTokenService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenService accessTokenService;
    private final RefreshTokenService refreshTokenService;
    private final InMemoryAccessTokenStore accessTokenStore;

    @Transactional
    public AuthResult register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicatedResourceException("Email already exists");
        }

        user.setPublicId(UUID.randomUUID());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        return generateTokens(savedUser);
    }

    @Transactional
    public AuthResult login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("Invalid email or password");
        }

        return generateTokens(user);
    }

    @Transactional
    public AuthResult refresh(String rawRefreshToken) {
        RefreshToken token = refreshTokenService.validateAndGetToken(rawRefreshToken)
                .orElseThrow(() -> new BusinessException("Invalid or expired refresh token"));

        User user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> new BusinessException("User not found"));

        refreshTokenService.markAsUsed(token);

        return generateTokens(user);
    }

    @Transactional
    public void logout(String accessToken, String rawRefreshToken) {
        if (accessToken != null) {
            accessTokenStore.remove(accessToken);
        }

        if (rawRefreshToken != null) {
            refreshTokenService.revoke(rawRefreshToken);
        }
    }

    public User getMe(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found"));
    }

    private AuthResult generateTokens(User user) {
        AccessTokenData accessTokenData = accessTokenService.generateToken(user);
        String rawRefreshToken = refreshTokenService.generateToken(user);

        return new AuthResult(accessTokenData, rawRefreshToken, user);
    }

    public record AuthResult(AccessTokenData accessTokenData, String rawRefreshToken, User user) {}
}
