package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygroup.*;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.GroupMessageRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.interfaces.rest.dto.studygroup.CreateGroupMessageRequest;
import com.studyrats.interfaces.rest.dto.studygroup.GroupMessageResponse;
import com.studyrats.interfaces.rest.mapper.GroupMessageRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupMessageService {

    private final GroupMessageRepository groupMessageRepository;
    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final GroupMessageRestMapper mapper;

    public List<GroupMessageResponse> findMessages(UUID authUserPublicId, UUID groupPublicId) {
        User authUser = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        validateActiveMember(group.getId(), authUser.getId());

        return groupMessageRepository.findByGroupIdOrderByCreatedAtAsc(group.getId()).stream()
                .map(msg -> {
                    User author = userRepository.findById(msg.getUserId())
                            .orElseThrow(() -> new ResourceNotFoundException("Author not found"));
                    return mapper.toResponse(msg, group, author, authUser);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public GroupMessageResponse sendMessage(UUID authUserPublicId, UUID groupPublicId, CreateGroupMessageRequest request) {
        User authUser = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        validateActiveMember(group.getId(), authUser.getId());

        GroupMessage message = GroupMessage.builder()
                .publicId(UUID.randomUUID())
                .groupId(group.getId())
                .userId(authUser.getId())
                .content(request.getContent())
                .createdAt(LocalDateTime.now())
                .build();

        GroupMessage saved = groupMessageRepository.save(message);

        return mapper.toResponse(saved, group, authUser, authUser);
    }

    @Transactional
    public void deleteMessage(UUID authUserPublicId, UUID groupPublicId, UUID messagePublicId) {
        User authUser = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember authMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), authUser.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (authMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member");
        }

        GroupMessage message = groupMessageRepository.findByPublicId(messagePublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        if (!message.getGroupId().equals(group.getId())) {
            throw new BusinessException("Message does not belong to this group");
        }

        boolean isAuthor = message.getUserId().equals(authUser.getId());
        boolean isAdminOrOwner = authMember.getRole() == GroupMemberRole.OWNER || authMember.getRole() == GroupMemberRole.ADMIN;

        if (!isAuthor && !isAdminOrOwner) {
            throw new BusinessException("You do not have permission to delete this message");
        }

        groupMessageRepository.delete(message);
    }

    private void validateActiveMember(Long groupId, Long userId) {
        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));
        if (member.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member");
        }
    }
}
