package com.studyrats.interfaces.rest.mapper;

import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.user.User;
import com.studyrats.interfaces.rest.dto.studygroup.StudyGroupResponse;
import com.studyrats.interfaces.rest.dto.studygroup.MyStudyGroupResponse;
import com.studyrats.interfaces.rest.dto.studygroup.GroupMemberResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class StudyGroupRestMapper {

    public StudyGroupResponse toResponse(StudyGroup group, UUID ownerPublicId) {
        if (group == null) return null;
        return StudyGroupResponse.builder()
                .publicId(group.getPublicId())
                .ownerUserPublicId(ownerPublicId)
                .name(group.getName())
                .description(group.getDescription())
                .visibility(group.getVisibility() != null ? group.getVisibility().name() : null)
                .inviteCode(group.getInviteCode())
                .createdAt(group.getCreatedAt())
                .updatedAt(group.getUpdatedAt())
                .build();
    }

    public MyStudyGroupResponse toMyResponse(StudyGroup group, GroupMember member, int membersCount) {
        if (group == null) return null;
        return MyStudyGroupResponse.builder()
                .publicId(group.getPublicId())
                .name(group.getName())
                .description(group.getDescription())
                .visibility(group.getVisibility() != null ? group.getVisibility().name() : null)
                .inviteCode(group.getInviteCode())
                .role(member != null && member.getRole() != null ? member.getRole().name() : null)
                .status(member != null && member.getStatus() != null ? member.getStatus().name() : null)
                .membersCount(membersCount)
                .createdAt(group.getCreatedAt())
                .updatedAt(group.getUpdatedAt())
                .build();
    }

    public GroupMemberResponse toMemberResponse(GroupMember member, User user) {
        if (member == null) return null;
        return GroupMemberResponse.builder()
                .publicId(member.getPublicId())
                .userPublicId(user != null ? user.getPublicId() : null)
                .userName(user != null ? user.getName() : null)
                .userEmail(user != null ? user.getEmail() : null)
                .course(user != null ? user.getCourse() : null)
                .institution(user != null ? user.getInstitution() : null)
                .role(member.getRole() != null ? member.getRole().name() : null)
                .status(member.getStatus() != null ? member.getStatus().name() : null)
                .joinedAt(member.getJoinedAt())
                .build();
    }
}
