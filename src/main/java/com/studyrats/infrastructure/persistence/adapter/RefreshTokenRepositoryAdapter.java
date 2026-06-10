package com.studyrats.infrastructure.persistence.adapter;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.studyrats.domain.model.auth.RefreshToken;
import com.studyrats.domain.repository.RefreshTokenRepository;
import com.studyrats.infrastructure.persistence.entity.RefreshTokenEntity;
import com.studyrats.infrastructure.persistence.mapper.RefreshTokenPersistenceMapper;
import com.studyrats.infrastructure.persistence.repository.JpaRefreshTokenRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final JpaRefreshTokenRepository jpaRepository;
    private final RefreshTokenPersistenceMapper mapper;

    @Override
    @Transactional
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenEntity entity = mapper.toEntity(refreshToken);

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }
        if (entity.getPublicId() == null) {
            entity.setPublicId(UUID.randomUUID());
        }

        RefreshTokenEntity savedEntity = jpaRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return jpaRepository.findByTokenHash(tokenHash)
                .map(mapper::toDomain);
    }
}
