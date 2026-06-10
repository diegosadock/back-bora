package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.infrastructure.persistence.entity.StudySessionEntity;
import org.springframework.stereotype.Component;

@Component
public class StudySessionPersistenceMapper {

    public StudySessionEntity toEntity(StudySession domain) {
        if (domain == null) return null;
        return StudySessionEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId())
                .userId(domain.getUserId())
                .groupId(domain.getGroupId())
                .subjectId(domain.getSubjectId())
                .topic(domain.getTopic())
                .studyMinutes(domain.getStudyMinutes())
                .focusLevel(domain.getFocusLevel())
                .difficulty(domain.getDifficulty())
                .status(domain.getStatus())
                .studyDate(domain.getStudyDate())
                .notes(domain.getNotes())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    public StudySession toDomain(StudySessionEntity entity) {
        if (entity == null) return null;
        return StudySession.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .userId(entity.getUserId())
                .groupId(entity.getGroupId())
                .subjectId(entity.getSubjectId())
                .topic(entity.getTopic())
                .studyMinutes(entity.getStudyMinutes())
                .focusLevel(entity.getFocusLevel())
                .difficulty(entity.getDifficulty())
                .status(entity.getStatus())
                .studyDate(entity.getStudyDate())
                .notes(entity.getNotes())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
