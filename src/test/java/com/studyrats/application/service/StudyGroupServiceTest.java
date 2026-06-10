package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberRole;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.GroupVisibility;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.interfaces.rest.dto.studygroup.CreateStudyGroupRequest;
import com.studyrats.interfaces.rest.dto.studygroup.UpdateStudyGroupRequest;
import com.studyrats.interfaces.rest.mapper.StudyGroupRestMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudyGroupServiceTest {

    @Mock private StudyGroupRepository studyGroupRepository;
    @Mock private GroupMemberRepository groupMemberRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserAchievementService userAchievementService;

    private StudyGroupService service;
    private User owner;
    private User memberUser;
    private StudyGroup group;

    @BeforeEach
    void setUp() {
        service = new StudyGroupService(
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                new StudyGroupRestMapper(),
                userAchievementService
        );
        owner = User.builder().id(1L).publicId(UUID.randomUUID()).name("Owner").email("owner@bora.com").build();
        memberUser = User.builder().id(2L).publicId(UUID.randomUUID()).name("Member").email("member@bora.com").build();
        group = StudyGroup.builder()
                .id(10L)
                .publicId(UUID.randomUUID())
                .ownerUserId(owner.getId())
                .name("Squad A3")
                .description("Entrega")
                .visibility(GroupVisibility.PUBLIC)
                .inviteCode("A3BORA")
                .build();
    }

    @Test
    void createGroup_ShouldCreateGroupMembershipAndAchievement() {
        when(userRepository.findByPublicId(owner.getPublicId())).thenReturn(Optional.of(owner));
        when(studyGroupRepository.existsByInviteCode(any())).thenReturn(false);
        when(studyGroupRepository.save(any(StudyGroup.class))).thenAnswer(invocation -> {
            StudyGroup saved = invocation.getArgument(0);
            saved.setId(group.getId());
            return saved;
        });

        var response = service.createGroup(owner.getPublicId(), createRequest("PUBLIC"));

        assertEquals("Squad A3", response.getName());
        assertEquals(owner.getPublicId(), response.getOwnerUserPublicId());
        verify(groupMemberRepository).save(any(GroupMember.class));
        verify(userAchievementService).unlockByCriteria(owner, "FIRST_GROUP_CREATED");
    }

    @Test
    void findMyGroups_ShouldReturnOnlyActiveMembershipsWithActiveCount() {
        GroupMember active = membership(memberUser.getId(), GroupMemberRole.MEMBER, GroupMemberStatus.ACTIVE);
        GroupMember left = membership(memberUser.getId(), GroupMemberRole.MEMBER, GroupMemberStatus.LEFT);
        when(userRepository.findByPublicId(memberUser.getPublicId())).thenReturn(Optional.of(memberUser));
        when(groupMemberRepository.findByUserId(memberUser.getId())).thenReturn(List.of(active, left));
        when(studyGroupRepository.findById(group.getId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupId(group.getId())).thenReturn(List.of(active, left, membership(owner.getId(), GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE)));

        var groups = service.findMyGroups(memberUser.getPublicId());

        assertEquals(1, groups.size());
        assertEquals(2, groups.get(0).getMembersCount());
        assertEquals("MEMBER", groups.get(0).getRole());
    }

    @Test
    void findByPublicId_ShouldRequireActiveMembershipAndReturnOwner() {
        when(userRepository.findByPublicId(memberUser.getPublicId())).thenReturn(Optional.of(memberUser));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), memberUser.getId()))
                .thenReturn(Optional.of(membership(memberUser.getId(), GroupMemberRole.MEMBER, GroupMemberStatus.ACTIVE)));
        when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));

        var response = service.findByPublicId(memberUser.getPublicId(), group.getPublicId());

        assertEquals(group.getPublicId(), response.getPublicId());
        assertEquals(owner.getPublicId(), response.getOwnerUserPublicId());
    }

    @Test
    void updateAndDelete_ShouldRequireOwner() {
        when(userRepository.findByPublicId(owner.getPublicId())).thenReturn(Optional.of(owner));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(studyGroupRepository.save(group)).thenReturn(group);

        var response = service.update(owner.getPublicId(), group.getPublicId(), updateRequest());

        assertEquals("Squad atualizado", response.getName());
        assertEquals(GroupVisibility.PRIVATE, group.getVisibility());

        when(groupMemberRepository.findByGroupId(group.getId()))
                .thenReturn(List.of(membership(owner.getId(), GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE)));
        service.delete(owner.getPublicId(), group.getPublicId());
        verify(studyGroupRepository).delete(group);
    }

    @Test
    void update_ShouldRejectNonOwner() {
        when(userRepository.findByPublicId(memberUser.getPublicId())).thenReturn(Optional.of(memberUser));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));

        assertThrows(BusinessException.class, () -> service.update(memberUser.getPublicId(), group.getPublicId(), updateRequest()));
        verify(studyGroupRepository, never()).save(any());
    }

    @Test
    void joinGroup_ShouldCreateMembershipForNewUser() {
        when(userRepository.findByPublicId(memberUser.getPublicId())).thenReturn(Optional.of(memberUser));
        when(studyGroupRepository.findByInviteCode("A3BORA")).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), memberUser.getId())).thenReturn(Optional.empty());
        when(groupMemberRepository.existsByGroupIdAndUserId(group.getId(), memberUser.getId())).thenReturn(false);
        when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));

        var response = service.joinGroup(memberUser.getPublicId(), "a3bora");

        assertEquals(group.getPublicId(), response.getPublicId());
        verify(groupMemberRepository).save(any(GroupMember.class));
    }

    @Test
    void joinGroup_ShouldReactivateExistingRemovedMemberAndRejectActiveMember() {
        GroupMember removed = membership(memberUser.getId(), GroupMemberRole.MEMBER, GroupMemberStatus.REMOVED);
        when(userRepository.findByPublicId(memberUser.getPublicId())).thenReturn(Optional.of(memberUser));
        when(studyGroupRepository.findByInviteCode("A3BORA")).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), memberUser.getId())).thenReturn(Optional.of(removed));
        when(groupMemberRepository.existsByGroupIdAndUserId(group.getId(), memberUser.getId())).thenReturn(true);
        when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));

        service.joinGroup(memberUser.getPublicId(), "A3BORA");

        assertEquals(GroupMemberStatus.ACTIVE, removed.getStatus());
        verify(groupMemberRepository).save(removed);

        GroupMember active = membership(memberUser.getId(), GroupMemberRole.MEMBER, GroupMemberStatus.ACTIVE);
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), memberUser.getId())).thenReturn(Optional.of(active));
        assertThrows(BusinessException.class, () -> service.joinGroup(memberUser.getPublicId(), "A3BORA"));
    }

    @Test
    void findMembersRemoveAndLeave_ShouldEnforceMembershipRules() {
        GroupMember admin = membership(owner.getId(), GroupMemberRole.ADMIN, GroupMemberStatus.ACTIVE);
        GroupMember member = membership(memberUser.getId(), GroupMemberRole.MEMBER, GroupMemberStatus.ACTIVE);
        when(userRepository.findByPublicId(owner.getPublicId())).thenReturn(Optional.of(owner));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), owner.getId())).thenReturn(Optional.of(admin));
        when(groupMemberRepository.findByGroupId(group.getId())).thenReturn(List.of(admin, member));
        when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));
        when(userRepository.findById(memberUser.getId())).thenReturn(Optional.of(memberUser));

        assertEquals(2, service.findMembers(owner.getPublicId(), group.getPublicId()).size());

        when(userRepository.findByPublicId(memberUser.getPublicId())).thenReturn(Optional.of(memberUser));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), memberUser.getId())).thenReturn(Optional.of(member));
        service.removeMember(owner.getPublicId(), group.getPublicId(), memberUser.getPublicId());

        service.leaveGroup(memberUser.getPublicId(), group.getPublicId());
        verify(groupMemberRepository, times(2)).delete(member);
    }

    @Test
    void removeMember_ShouldRejectRemovingOwnerAndLeaveShouldRejectOwner() {
        GroupMember ownerMembership = membership(owner.getId(), GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE);
        when(userRepository.findByPublicId(owner.getPublicId())).thenReturn(Optional.of(owner));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), owner.getId())).thenReturn(Optional.of(ownerMembership));

        assertThrows(BusinessException.class, () -> service.removeMember(owner.getPublicId(), group.getPublicId(), owner.getPublicId()));
        assertThrows(BusinessException.class, () -> service.leaveGroup(owner.getPublicId(), group.getPublicId()));
    }

    @Test
    void findByPublicId_ShouldRejectInactiveMembership() {
        when(userRepository.findByPublicId(memberUser.getPublicId())).thenReturn(Optional.of(memberUser));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), memberUser.getId()))
                .thenReturn(Optional.of(membership(memberUser.getId(), GroupMemberRole.MEMBER, GroupMemberStatus.REMOVED)));

        assertThrows(BusinessException.class, () -> service.findByPublicId(memberUser.getPublicId(), group.getPublicId()));
    }

    @Test
    void createGroup_ShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByPublicId(owner.getPublicId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.createGroup(owner.getPublicId(), createRequest("PUBLIC")));
    }

    private CreateStudyGroupRequest createRequest(String visibility) {
        CreateStudyGroupRequest request = new CreateStudyGroupRequest();
        request.setName("Squad A3");
        request.setDescription("Entrega");
        request.setVisibility(visibility);
        return request;
    }

    private UpdateStudyGroupRequest updateRequest() {
        UpdateStudyGroupRequest request = new UpdateStudyGroupRequest();
        request.setName("Squad atualizado");
        request.setDescription("Nova descricao");
        request.setVisibility("PRIVATE");
        return request;
    }

    private GroupMember membership(Long userId, GroupMemberRole role, GroupMemberStatus status) {
        return GroupMember.builder()
                .id(userId + 100)
                .publicId(UUID.randomUUID())
                .groupId(group.getId())
                .userId(userId)
                .role(role)
                .status(status)
                .build();
    }
}
