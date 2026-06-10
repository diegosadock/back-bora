package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.studygroup.GroupVisibility;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.infrastructure.persistence.entity.StudyGroupEntity;
import org.springframework.stereotype.Component;

@Component
public class StudyGroupPersistenceMapper {

    public StudyGroup toDomain(StudyGroupEntity entity) {
        if (entity == null) {
            return null;
        }

        return StudyGroup.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .ownerUserId(entity.getOwnerUserId())
                .name(entity.getName())
                .description(entity.getDescription())
                .visibility(GroupVisibility.valueOf(entity.getVisibility()))
                .inviteCode(entity.getInviteCode())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public StudyGroupEntity toEntity(StudyGroup domain) {
        if (domain == null) {
            return null;
        }

        return StudyGroupEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId())
                .ownerUserId(domain.getOwnerUserId())
                .name(domain.getName())
                .description(domain.getDescription())
                .visibility(domain.getVisibility() != null ? domain.getVisibility().name() : null)
                .inviteCode(domain.getInviteCode())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
