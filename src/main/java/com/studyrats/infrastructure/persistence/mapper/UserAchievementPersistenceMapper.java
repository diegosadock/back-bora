package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.achievement.UserAchievement;
import com.studyrats.infrastructure.persistence.entity.UserAchievementEntity;
import org.springframework.stereotype.Component;

@Component
public class UserAchievementPersistenceMapper {

    public UserAchievementEntity toEntity(UserAchievement domain) {
        if (domain == null) return null;
        return UserAchievementEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId())
                .userId(domain.getUserId())
                .achievementId(domain.getAchievementId())
                .unlockedAt(domain.getUnlockedAt())
                .build();
    }

    public UserAchievement toDomain(UserAchievementEntity entity) {
        if (entity == null) return null;
        return UserAchievement.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .userId(entity.getUserId())
                .achievementId(entity.getAchievementId())
                .unlockedAt(entity.getUnlockedAt())
                .build();
    }
}
