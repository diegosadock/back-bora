package com.studyrats.infrastructure.persistence.mapper;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.studyrats.domain.model.auth.RefreshToken;
import com.studyrats.infrastructure.persistence.entity.RefreshTokenEntity;
import com.studyrats.infrastructure.persistence.entity.UserEntity;
import com.studyrats.infrastructure.persistence.repository.JpaUserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RefreshTokenPersistenceMapper {

    private final JpaUserRepository userRepository;

    public RefreshToken toDomain(RefreshTokenEntity entity) {
        if (entity == null) {
            return null;
        }

        return RefreshToken.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId() != null ? entity.getPublicId().toString() : null)
                .userId(entity.getUser() != null ? entity.getUser().getId() : null)
                .tokenHash(entity.getTokenHash())
                .expiresAt(entity.getExpiresAt())
                .usedAt(entity.getUsedAt())
                .revokedAt(entity.getRevokedAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public RefreshTokenEntity toEntity(RefreshToken domain) {
        if (domain == null) {
            return null;
        }

        UserEntity userEntity = null;
        if (domain.getUserId() != null) {
            userEntity = userRepository.findById(domain.getUserId()).orElse(null);
        }

        return RefreshTokenEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId() != null ? UUID.fromString(domain.getPublicId()) : null)
                .user(userEntity)
                .tokenHash(domain.getTokenHash())
                .expiresAt(domain.getExpiresAt())
                .usedAt(domain.getUsedAt())
                .revokedAt(domain.getRevokedAt())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
