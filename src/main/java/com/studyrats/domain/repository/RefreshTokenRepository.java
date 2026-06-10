package com.studyrats.domain.repository;

import java.util.Optional;

import com.studyrats.domain.model.auth.RefreshToken;

public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByTokenHash(String tokenHash);
}
