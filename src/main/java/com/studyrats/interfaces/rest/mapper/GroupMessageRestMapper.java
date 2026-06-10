package com.studyrats.interfaces.rest.mapper;

import com.studyrats.domain.model.studygroup.GroupMessage;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.user.User;
import com.studyrats.interfaces.rest.dto.studygroup.GroupMessageResponse;
import org.springframework.stereotype.Component;

@Component
public class GroupMessageRestMapper {

    public GroupMessageResponse toResponse(GroupMessage message, StudyGroup group, User messageAuthor, User authenticatedUser) {
        if (message == null) return null;
        
        return GroupMessageResponse.builder()
                .publicId(message.getPublicId())
                .groupPublicId(group.getPublicId())
                .userPublicId(messageAuthor.getPublicId())
                .userName(messageAuthor.getName())
                .content(message.getContent())
                .createdAt(message.getCreatedAt())
                .updatedAt(message.getUpdatedAt())
                .isMine(messageAuthor.getId().equals(authenticatedUser.getId()))
                .build();
    }
}
