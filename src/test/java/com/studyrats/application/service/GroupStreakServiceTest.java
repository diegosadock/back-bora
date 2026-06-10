package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberRole;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.studysession.Difficulty;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupStreakServiceTest {

    @Mock private StudyGroupRepository studyGroupRepository;
    @Mock private GroupMemberRepository groupMemberRepository;
    @Mock private UserRepository userRepository;
    @Mock private StudySessionRepository studySessionRepository;

    private GroupStreakService service;
    private User diego;
    private User ana;
    private StudyGroup group;

    @BeforeEach
    void setUp() {
        service = new GroupStreakService(studyGroupRepository, groupMemberRepository, userRepository, studySessionRepository);
        diego = User.builder().id(1L).publicId(UUID.randomUUID()).name("Diego").build();
        ana = User.builder().id(2L).publicId(UUID.randomUUID()).name("Ana").build();
        group = StudyGroup.builder().id(10L).publicId(UUID.randomUUID()).name("Bora").build();
    }

    @Test
    void calculateStreak_ShouldCountFromTodayOrYesterdayAndIgnoreInProgress() {
        LocalDate today = LocalDate.of(2026, 6, 9);

        assertEquals(3, service.calculateStreak(List.of(
                session(diego, StudySessionStatus.COMPLETED, today),
                session(diego, StudySessionStatus.COMPLETED, today.minusDays(1)),
                session(diego, StudySessionStatus.COMPLETED, today.minusDays(2)),
                session(diego, StudySessionStatus.IN_PROGRESS, today.minusDays(3))
        ), today));
        assertEquals(2, service.calculateStreak(List.of(
                session(diego, StudySessionStatus.COMPLETED, today.minusDays(1)),
                session(diego, StudySessionStatus.COMPLETED, today.minusDays(2))
        ), today));
        assertEquals(0, service.calculateStreak(List.of(
                session(diego, StudySessionStatus.COMPLETED, today.minusDays(2))
        ), today));
        assertEquals(0, service.calculateStreak(List.of(), today));
    }

    @Test
    void getGroupStreaks_ShouldReturnActiveMembersWithLastCompletedDate() {
        LocalDate today = LocalDate.now();
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(Optional.of(member(diego, GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE)));
        when(groupMemberRepository.findByGroupId(group.getId())).thenReturn(List.of(
                member(diego, GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE),
                member(ana, GroupMemberRole.MEMBER, GroupMemberStatus.ACTIVE),
                member(User.builder().id(3L).build(), GroupMemberRole.MEMBER, GroupMemberStatus.REMOVED)
        ));
        when(userRepository.findById(diego.getId())).thenReturn(Optional.of(diego));
        when(userRepository.findById(ana.getId())).thenReturn(Optional.of(ana));
        when(studySessionRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(List.of(
                session(diego, StudySessionStatus.COMPLETED, today),
                session(diego, StudySessionStatus.COMPLETED, today.minusDays(1)),
                session(diego, StudySessionStatus.IN_PROGRESS, today.plusDays(1))
        ));
        when(studySessionRepository.findByGroupIdAndUserId(group.getId(), ana.getId())).thenReturn(List.of(
                session(ana, StudySessionStatus.IN_PROGRESS, today)
        ));

        var streaks = service.getGroupStreaks(diego.getPublicId(), group.getPublicId());

        assertEquals(2, streaks.size());
        assertEquals("Diego", streaks.get(0).getUserName());
        assertEquals(2, streaks.get(0).getStreakDays());
        assertEquals(today, streaks.get(0).getLastStudyDate());
        assertEquals("Ana", streaks.get(1).getUserName());
        assertEquals(0, streaks.get(1).getStreakDays());
        assertNull(streaks.get(1).getLastStudyDate());
    }

    @Test
    void getGroupStreaks_ShouldRejectMissingAndInactiveMemberships() {
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId()))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(member(diego, GroupMemberRole.MEMBER, GroupMemberStatus.REMOVED)));

        assertThrows(BusinessException.class, () -> service.getGroupStreaks(diego.getPublicId(), group.getPublicId()));
        BusinessException exception = assertThrows(BusinessException.class, () -> service.getGroupStreaks(diego.getPublicId(), group.getPublicId()));
        assertTrue(exception.getMessage().contains("active member"));
    }

    @Test
    void getGroupStreaks_ShouldThrowWhenMemberUserIsMissing() {
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(Optional.of(member(diego, GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE)));
        when(groupMemberRepository.findByGroupId(group.getId())).thenReturn(List.of(member(ana, GroupMemberRole.MEMBER, GroupMemberStatus.ACTIVE)));
        when(userRepository.findById(ana.getId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getGroupStreaks(diego.getPublicId(), group.getPublicId()));
    }

    private GroupMember member(User user, GroupMemberRole role, GroupMemberStatus status) {
        return GroupMember.builder()
                .groupId(group.getId())
                .userId(user.getId())
                .role(role)
                .status(status)
                .build();
    }

    private StudySession session(User user, StudySessionStatus status, LocalDate date) {
        return StudySession.builder()
                .publicId(UUID.randomUUID())
                .groupId(group.getId())
                .userId(user.getId())
                .status(status)
                .studyMinutes(30)
                .difficulty(Difficulty.MEDIUM)
                .studyDate(date)
                .build();
    }
}
