package com.studyrats.interfaces.rest.mapper;

import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.interfaces.rest.dto.CreateAchievementRequest;
import com.studyrats.interfaces.rest.dto.AchievementResponse;
import org.springframework.stereotype.Component;

@Component
public class AchievementRestMapper {

    public Achievement toModel(CreateAchievementRequest request) {
        if (request == null) return null;
        return Achievement.builder()
                .name(request.getName())
                .description(request.getDescription())
                .criteria(request.getCriteria())
                .points(request.getPoints())
                .build();
    }

    public AchievementResponse toResponse(Achievement model) {
        if (model == null) return null;
        return AchievementResponse.builder()
                .publicId(model.getPublicId())
                .name(model.getName())
                .description(model.getDescription())
                .criteria(model.getCriteria())
                .points(model.getPoints())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }
}
