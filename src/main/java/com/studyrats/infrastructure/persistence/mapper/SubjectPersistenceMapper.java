package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.subject.Subject;
import com.studyrats.infrastructure.persistence.entity.SubjectEntity;
import org.springframework.stereotype.Component;

@Component
public class SubjectPersistenceMapper {

    public SubjectEntity toEntity(Subject domain) {
        if (domain == null) return null;
        return SubjectEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId())
                .name(domain.getName())
                .description(domain.getDescription())
                .category(domain.getCategory())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    public Subject toDomain(SubjectEntity entity) {
        if (entity == null) return null;
        return Subject.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .name(entity.getName())
                .description(entity.getDescription())
                .category(entity.getCategory())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
