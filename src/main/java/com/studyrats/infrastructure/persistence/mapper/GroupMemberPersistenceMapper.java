package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberRole;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.infrastructure.persistence.entity.GroupMemberEntity;
import org.springframework.stereotype.Component;

@Component
public class GroupMemberPersistenceMapper {

    public GroupMember toDomain(GroupMemberEntity entity) {
        if (entity == null) {
            return null;
        }

        return GroupMember.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .groupId(entity.getGroupId())
                .userId(entity.getUserId())
                .role(GroupMemberRole.valueOf(entity.getRole()))
                .status(GroupMemberStatus.valueOf(entity.getStatus()))
                .joinedAt(entity.getJoinedAt())
                .build();
    }

    public GroupMemberEntity toEntity(GroupMember domain) {
        if (domain == null) {
            return null;
        }

        return GroupMemberEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId())
                .groupId(domain.getGroupId())
                .userId(domain.getUserId())
                .role(domain.getRole() != null ? domain.getRole().name() : null)
                .status(domain.getStatus() != null ? domain.getStatus().name() : null)
                .joinedAt(domain.getJoinedAt())
                .build();
    }
}
