package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.studygroup.GroupMessage;
import com.studyrats.infrastructure.persistence.entity.GroupMessageEntity;
import org.springframework.stereotype.Component;

@Component
public class GroupMessagePersistenceMapper {

    public GroupMessage toDomain(GroupMessageEntity entity) {
        if (entity == null) return null;
        return GroupMessage.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .groupId(entity.getGroupId())
                .userId(entity.getUserId())
                .content(entity.getContent())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public GroupMessageEntity toEntity(GroupMessage domain) {
        if (domain == null) return null;
        return GroupMessageEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId())
                .groupId(domain.getGroupId())
                .userId(domain.getUserId())
                .content(domain.getContent())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
