package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygroup.*;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.interfaces.rest.dto.studygroup.*;
import com.studyrats.interfaces.rest.mapper.StudyGroupRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudyGroupService {

    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final StudyGroupRestMapper studyGroupRestMapper;
    private final UserAchievementService userAchievementService;

    @Transactional
    public StudyGroupResponse createGroup(UUID authUserPublicId, CreateStudyGroupRequest request) {
        User creator = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String inviteCode = generateInviteCode();

        StudyGroup group = StudyGroup.builder()
                .publicId(UUID.randomUUID())
                .ownerUserId(creator.getId())
                .name(request.getName())
                .description(request.getDescription())
                .visibility(GroupVisibility.valueOf(request.getVisibility().toUpperCase()))
                .inviteCode(inviteCode)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        StudyGroup savedGroup = studyGroupRepository.save(group);

        GroupMember member = GroupMember.builder()
                .publicId(UUID.randomUUID())
                .groupId(savedGroup.getId())
                .userId(creator.getId())
                .role(GroupMemberRole.OWNER)
                .status(GroupMemberStatus.ACTIVE)
                .joinedAt(LocalDateTime.now())
                .build();

        groupMemberRepository.save(member);

        userAchievementService.unlockByCriteria(creator, "FIRST_GROUP_CREATED");

        return studyGroupRestMapper.toResponse(savedGroup, creator.getPublicId());
    }

    public List<MyStudyGroupResponse> findMyGroups(UUID authUserPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<GroupMember> memberships = groupMemberRepository.findByUserId(user.getId());

        return memberships.stream()
                .filter(m -> m.getStatus() == GroupMemberStatus.ACTIVE)
                .map(m -> {
                    StudyGroup group = studyGroupRepository.findById(m.getGroupId())
                            .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
                    List<GroupMember> members = groupMemberRepository.findByGroupId(group.getId());
                    long activeCount = members.stream()
                            .filter(member -> member.getStatus() == GroupMemberStatus.ACTIVE)
                            .count();
                    return studyGroupRestMapper.toMyResponse(group, m, (int) activeCount);
                })
                .collect(Collectors.toList());
    }

    public StudyGroupResponse findByPublicId(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (member.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        User owner = userRepository.findById(group.getOwnerUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));

        return studyGroupRestMapper.toResponse(group, owner.getPublicId());
    }

    @Transactional
    public StudyGroupResponse update(UUID authUserPublicId, UUID groupPublicId, UpdateStudyGroupRequest request) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        if (!group.getOwnerUserId().equals(user.getId())) {
            throw new BusinessException("Only the owner can update the group");
        }

        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group.setVisibility(GroupVisibility.valueOf(request.getVisibility().toUpperCase()));
        group.setUpdatedAt(LocalDateTime.now());

        StudyGroup savedGroup = studyGroupRepository.save(group);

        return studyGroupRestMapper.toResponse(savedGroup, user.getPublicId());
    }

    @Transactional
    public void delete(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        if (!group.getOwnerUserId().equals(user.getId())) {
            throw new BusinessException("Only the owner can delete the group");
        }

        // Delete all memberships
        List<GroupMember> members = groupMemberRepository.findByGroupId(group.getId());
        for (GroupMember member : members) {
            groupMemberRepository.delete(member);
        }

        studyGroupRepository.delete(group);
    }

    @Transactional
    public StudyGroupResponse joinGroup(UUID authUserPublicId, String inviteCode) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByInviteCode(inviteCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Group with the given invite code not found"));

        groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .ifPresent(member -> {
                    if (member.getStatus() == GroupMemberStatus.ACTIVE) {
                        throw new BusinessException("User is already an active member of this group");
                    } else {
                        // Reactivate membership
                        member.setStatus(GroupMemberStatus.ACTIVE);
                        member.setJoinedAt(LocalDateTime.now());
                        groupMemberRepository.save(member);
                    }
                });

        if (!groupMemberRepository.existsByGroupIdAndUserId(group.getId(), user.getId())) {
            GroupMember member = GroupMember.builder()
                    .publicId(UUID.randomUUID())
                    .groupId(group.getId())
                    .userId(user.getId())
                    .role(GroupMemberRole.MEMBER)
                    .status(GroupMemberStatus.ACTIVE)
                    .joinedAt(LocalDateTime.now())
                    .build();
            groupMemberRepository.save(member);
        }

        User owner = userRepository.findById(group.getOwnerUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));

        return studyGroupRestMapper.toResponse(group, owner.getPublicId());
    }

    public List<GroupMemberResponse> findMembers(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        List<GroupMember> members = groupMemberRepository.findByGroupId(group.getId());

        return members.stream()
                .filter(m -> m.getStatus() == GroupMemberStatus.ACTIVE)
                .map(m -> {
                    User memberUser = userRepository.findById(m.getUserId())
                            .orElseThrow(() -> new ResourceNotFoundException("Member user not found"));
                    return studyGroupRestMapper.toMemberResponse(m, memberUser);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void removeMember(UUID authUserPublicId, UUID groupPublicId, UUID memberUserPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        if (currentMember.getRole() != GroupMemberRole.OWNER && currentMember.getRole() != GroupMemberRole.ADMIN) {
            throw new BusinessException("Only owners and admins can remove members");
        }

        User memberToRemoveUser = userRepository.findByPublicId(memberUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Member to remove not found"));

        GroupMember memberToRemove = groupMemberRepository.findByGroupIdAndUserId(group.getId(), memberToRemoveUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Membership not found"));

        if (memberToRemove.getRole() == GroupMemberRole.OWNER) {
            throw new BusinessException("Cannot remove the owner of the group");
        }

        groupMemberRepository.delete(memberToRemove);
    }

    @Transactional
    public void leaveGroup(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getRole() == GroupMemberRole.OWNER) {
            throw new BusinessException("O dono do squad não pode sair. Transfira a liderança ou exclua o squad.");
        }

        groupMemberRepository.delete(currentMember);
    }

    private String generateInviteCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();
        String code;
        do {
            StringBuilder sb = new StringBuilder(8);
            for (int i = 0; i < 8; i++) {
                sb.append(chars.charAt(random.nextInt(chars.length())));
            }
            code = sb.toString();
        } while (studyGroupRepository.existsByInviteCode(code));
        return code;
    }
}
