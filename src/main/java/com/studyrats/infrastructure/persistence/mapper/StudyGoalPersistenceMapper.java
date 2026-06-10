package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.studygoal.StudyGoal;
import com.studyrats.infrastructure.persistence.entity.StudyGoalEntity;
import org.springframework.stereotype.Component;

@Component
public class StudyGoalPersistenceMapper {

    public StudyGoalEntity toEntity(StudyGoal domain) {
        if (domain == null) return null;
        return StudyGoalEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId())
                .userId(domain.getUserId())
                .groupId(domain.getGroupId())
                .subjectId(domain.getSubjectId())
                .title(domain.getTitle())
                .targetMinutes(domain.getTargetMinutes())
                .startDate(domain.getStartDate())
                .endDate(domain.getEndDate())
                .status(domain.getStatus())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    public StudyGoal toDomain(StudyGoalEntity entity) {
        if (entity == null) return null;
        return StudyGoal.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .userId(entity.getUserId())
                .groupId(entity.getGroupId())
                .subjectId(entity.getSubjectId())
                .title(entity.getTitle())
                .targetMinutes(entity.getTargetMinutes())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
