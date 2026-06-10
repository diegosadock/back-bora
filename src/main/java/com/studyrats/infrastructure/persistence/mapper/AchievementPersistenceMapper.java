package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.infrastructure.persistence.entity.AchievementEntity;
import org.springframework.stereotype.Component;

@Component
public class AchievementPersistenceMapper {

    public AchievementEntity toEntity(Achievement domain) {
        if (domain == null) return null;
        return AchievementEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId())
                .name(domain.getName())
                .description(domain.getDescription())
                .criteria(domain.getCriteria())
                .points(domain.getPoints())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    public Achievement toDomain(AchievementEntity entity) {
        if (entity == null) return null;
        return Achievement.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .name(entity.getName())
                .description(entity.getDescription())
                .criteria(entity.getCriteria())
                .points(entity.getPoints())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
