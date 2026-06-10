package com.studyrats.interfaces.rest.mapper;

import com.studyrats.domain.model.achievement.UserAchievement;
import com.studyrats.interfaces.rest.dto.UserAchievementResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserAchievementRestMapper {

    public UserAchievementResponse toResponse(UserAchievement model, UUID userPublicId, UUID achievementPublicId) {
        if (model == null) return null;
        return UserAchievementResponse.builder()
                .publicId(model.getPublicId())
                .userPublicId(userPublicId)
                .achievementPublicId(achievementPublicId)
                .unlockedAt(model.getUnlockedAt())
                .build();
    }
}
