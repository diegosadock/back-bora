package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.DuplicatedResourceException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.domain.model.achievement.UserAchievement;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberRole;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.GroupMessage;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.studysession.Difficulty;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.AchievementRepository;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.GroupMessageRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.SubjectRepository;
import com.studyrats.domain.repository.UserAchievementRepository;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.interfaces.rest.dto.studygroup.CreateGroupMessageRequest;
import com.studyrats.interfaces.rest.dto.studygroup.GroupActivityResponse;
import com.studyrats.interfaces.rest.dto.studygroup.GroupRankingItemResponse;
import com.studyrats.interfaces.rest.mapper.GroupMessageRestMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupSocialServicesTest {

    @Mock private StudyGroupRepository studyGroupRepository;
    @Mock private GroupMemberRepository groupMemberRepository;
    @Mock private UserRepository userRepository;
    @Mock private StudySessionRepository studySessionRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private GroupStreakService groupStreakService;
    @Mock private GroupRankingService groupRankingService;
    @Mock private GroupActivityService groupActivityService;
    @Mock private GroupMessageRepository groupMessageRepository;
    @Mock private UserAchievementRepository userAchievementRepository;
    @Mock private AchievementRepository achievementRepository;

    private User diego;
    private User ana;
    private StudyGroup group;
    private Subject quality;

    @BeforeEach
    void setUp() {
        diego = User.builder()
                .id(1L)
                .publicId(UUID.randomUUID())
                .name("Diego")
                .country("BR")
                .course("ADS")
                .build();
        ana = User.builder()
                .id(2L)
                .publicId(UUID.randomUUID())
                .name("Ana")
                .country("BR")
                .course("Engenharia")
                .build();
        group = StudyGroup.builder()
                .id(10L)
                .publicId(UUID.randomUUID())
                .name("Bora Qualidade")
                .build();
        quality = Subject.builder()
                .id(20L)
                .publicId(UUID.randomUUID())
                .name("Qualidade de Software")
                .category("Software")
                .build();
    }

    @Test
    void groupActivityFeed_ShouldShowOnlyCompletedSessionsAndActiveMembers() {
        GroupActivityService service = new GroupActivityService(
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                studySessionRepository,
                subjectRepository
        );
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(Optional.of(member(diego, GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE)));
        when(studySessionRepository.findByGroupId(group.getId())).thenReturn(List.of(
                session(diego, StudySessionStatus.COMPLETED, 50, LocalDate.now(), LocalDateTime.now().minusMinutes(5)),
                session(ana, StudySessionStatus.IN_PROGRESS, 500, LocalDate.now(), LocalDateTime.now())
        ));
        when(userRepository.findById(diego.getId())).thenReturn(Optional.of(diego));
        when(subjectRepository.findById(quality.getId())).thenReturn(Optional.of(quality));
        when(groupMemberRepository.findByGroupId(group.getId())).thenReturn(List.of(
                member(diego, GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE),
                member(ana, GroupMemberRole.MEMBER, GroupMemberStatus.REMOVED)
        ));

        List<GroupActivityResponse> feed = service.getGroupFeed(diego.getPublicId(), group.getPublicId());

        assertEquals(2, feed.size());
        assertTrue(feed.stream().anyMatch(item -> "STUDY_SESSION_CREATED".equals(item.getType()) && item.getStudyMinutes() == 50));
        assertTrue(feed.stream().anyMatch(item -> "MEMBER_JOINED".equals(item.getType()) && item.getUserName().equals("Diego")));
        assertFalse(feed.stream().anyMatch(item -> item.getStudyMinutes() != null && item.getStudyMinutes() == 500));
    }

    @Test
    void groupActivityFeed_ShouldRejectInactiveCurrentMember() {
        GroupActivityService service = new GroupActivityService(
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                studySessionRepository,
                subjectRepository
        );
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(Optional.of(member(diego, GroupMemberRole.MEMBER, GroupMemberStatus.REMOVED)));

        assertThrows(BusinessException.class, () -> service.getGroupFeed(diego.getPublicId(), group.getPublicId()));
    }

    @Test
    void groupRanking_ShouldIgnoreInProgressMinutesAndAssignPositions() {
        GroupRankingService service = new GroupRankingService(
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                studySessionRepository,
                groupStreakService
        );
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(Optional.of(member(diego, GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE)));
        when(groupMemberRepository.findByGroupId(group.getId())).thenReturn(List.of(
                member(diego, GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE),
                member(ana, GroupMemberRole.MEMBER, GroupMemberStatus.ACTIVE)
        ));
        when(userRepository.findById(diego.getId())).thenReturn(Optional.of(diego));
        when(userRepository.findById(ana.getId())).thenReturn(Optional.of(ana));
        when(studySessionRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(List.of(
                session(diego, StudySessionStatus.COMPLETED, 80, LocalDate.now(), LocalDateTime.now()),
                session(diego, StudySessionStatus.IN_PROGRESS, 900, LocalDate.now(), LocalDateTime.now())
        ));
        when(studySessionRepository.findByGroupIdAndUserId(group.getId(), ana.getId())).thenReturn(List.of(
                session(ana, StudySessionStatus.COMPLETED, 120, LocalDate.now(), LocalDateTime.now())
        ));
        when(groupStreakService.calculateStreak(anyList(), any(LocalDate.class))).thenReturn(3);

        List<GroupRankingItemResponse> ranking = service.getGroupRanking(diego.getPublicId(), group.getPublicId());

        assertEquals("Ana", ranking.get(0).getUserName());
        assertEquals(1, ranking.get(0).getPosition());
        assertEquals(120, ranking.get(0).getTotalMinutes());
        assertEquals("Diego", ranking.get(1).getUserName());
        assertEquals(2, ranking.get(1).getPosition());
        assertEquals(80, ranking.get(1).getTotalMinutes());
        assertEquals(1.33, ranking.get(1).getTotalHours());
    }

    @Test
    void groupDashboard_ShouldUseCompletedSessionsForWeeklyTotalsAndKeepCurrentActivityCount() {
        GroupDashboardService service = new GroupDashboardService(
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                studySessionRepository,
                subjectRepository,
                groupStreakService,
                groupRankingService,
                groupActivityService
        );
        LocalDate today = LocalDate.now();
        GroupRankingItemResponse me = GroupRankingItemResponse.builder()
                .position(2)
                .userPublicId(diego.getPublicId())
                .userName("Diego")
                .totalMinutes(80)
                .build();
        GroupRankingItemResponse leader = GroupRankingItemResponse.builder()
                .position(1)
                .userPublicId(ana.getPublicId())
                .userName("Ana")
                .totalMinutes(120)
                .build();
        GroupActivityResponse activity = GroupActivityResponse.builder()
                .type("STUDY_SESSION_CREATED")
                .userName("Ana")
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(Optional.of(member(diego, GroupMemberRole.MEMBER, GroupMemberStatus.ACTIVE)));
        when(studySessionRepository.findByGroupId(group.getId())).thenReturn(List.of(
                session(diego, StudySessionStatus.COMPLETED, 80, today, LocalDateTime.now()),
                session(diego, StudySessionStatus.IN_PROGRESS, 400, today, LocalDateTime.now()),
                session(ana, StudySessionStatus.COMPLETED, 120, today, LocalDateTime.now())
        ));
        when(studySessionRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(List.of(
                session(diego, StudySessionStatus.COMPLETED, 80, today, LocalDateTime.now())
        ));
        when(groupStreakService.calculateStreak(anyList(), eq(today))).thenReturn(4);
        when(groupRankingService.getGroupRanking(diego.getPublicId(), group.getPublicId())).thenReturn(List.of(leader, me));
        when(groupActivityService.getGroupFeed(diego.getPublicId(), group.getPublicId())).thenReturn(List.of(activity));
        when(subjectRepository.findById(quality.getId())).thenReturn(Optional.of(quality));

        var dashboard = service.getDashboard(diego.getPublicId(), group.getPublicId());

        assertEquals(group.getPublicId(), dashboard.getGroupPublicId());
        assertEquals(80, dashboard.getMyTotalMinutesThisWeek());
        assertEquals(200, dashboard.getGroupTotalMinutesThisWeek());
        assertEquals(4, dashboard.getMyStreak());
        assertEquals(2, dashboard.getMyRankingPosition());
        assertEquals(2, dashboard.getActiveMembersToday());
        assertEquals("Qualidade de Software", dashboard.getMostStudiedSubject());
        assertEquals(1, dashboard.getRecentActivities().size());
        assertEquals(2, dashboard.getRankingPreview().size());
    }

    @Test
    void groupMessageService_ShouldFindSendAndDeleteMessagesWithPermissions() {
        GroupMessageRestMapper mapper = new GroupMessageRestMapper();
        GroupMessageService service = new GroupMessageService(
                groupMessageRepository,
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                mapper
        );
        GroupMessage message = message(diego, "Bora finalizar a A3");
        CreateGroupMessageRequest request = new CreateGroupMessageRequest();
        request.setContent("Status da cobertura?");

        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(Optional.of(member(diego, GroupMemberRole.OWNER, GroupMemberStatus.ACTIVE)));
        when(groupMessageRepository.findByGroupIdOrderByCreatedAtAsc(group.getId())).thenReturn(List.of(message));
        when(userRepository.findById(diego.getId())).thenReturn(Optional.of(diego));
        when(groupMessageRepository.save(any(GroupMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(groupMessageRepository.findByPublicId(message.getPublicId())).thenReturn(Optional.of(message));

        var messages = service.findMessages(diego.getPublicId(), group.getPublicId());
        var sent = service.sendMessage(diego.getPublicId(), group.getPublicId(), request);

        assertEquals(1, messages.size());
        assertTrue(messages.get(0).isMine());
        assertEquals("Status da cobertura?", sent.getContent());

        service.deleteMessage(diego.getPublicId(), group.getPublicId(), message.getPublicId());

        verify(groupMessageRepository).delete(message);
    }

    @Test
    void groupMessageService_ShouldRejectUnauthorizedDeletionAndWrongGroupMessage() {
        GroupMessageRestMapper mapper = new GroupMessageRestMapper();
        GroupMessageService service = new GroupMessageService(
                groupMessageRepository,
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                mapper
        );
        GroupMessage anaMessage = message(ana, "Mensagem da Ana");
        GroupMessage otherGroupMessage = message(ana, "Outro grupo");
        otherGroupMessage.setGroupId(999L);

        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId())).thenReturn(Optional.of(member(diego, GroupMemberRole.MEMBER, GroupMemberStatus.ACTIVE)));
        when(groupMessageRepository.findByPublicId(anaMessage.getPublicId())).thenReturn(Optional.of(anaMessage));
        when(groupMessageRepository.findByPublicId(otherGroupMessage.getPublicId())).thenReturn(Optional.of(otherGroupMessage));

        assertThrows(BusinessException.class, () -> service.deleteMessage(diego.getPublicId(), group.getPublicId(), anaMessage.getPublicId()));
        assertThrows(BusinessException.class, () -> service.deleteMessage(diego.getPublicId(), group.getPublicId(), otherGroupMessage.getPublicId()));
        verify(groupMessageRepository, never()).delete(any());
    }

    @Test
    void userAchievementService_ShouldUnlockFindRejectDuplicateAndUnlockByCriteria() {
        UserAchievementService service = new UserAchievementService(userAchievementRepository, userRepository, achievementRepository);
        Achievement firstSession = Achievement.builder()
                .id(50L)
                .publicId(UUID.randomUUID())
                .name("Primeira sessao")
                .criteria("FIRST_SESSION")
                .points(10)
                .build();
        UserAchievement existing = UserAchievement.builder()
                .id(60L)
                .publicId(UUID.randomUUID())
                .userId(diego.getId())
                .achievementId(firstSession.getId())
                .unlockedAt(LocalDateTime.now())
                .build();

        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(achievementRepository.findByPublicId(firstSession.getPublicId())).thenReturn(Optional.of(firstSession));
        when(userAchievementRepository.findByUserIdAndAchievementId(diego.getId(), firstSession.getId()))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existing));
        when(userAchievementRepository.save(any(UserAchievement.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userAchievementRepository.findByUserId(diego.getId())).thenReturn(List.of(existing));

        UserAchievement unlocked = service.unlockAchievement(diego.getPublicId(), firstSession.getPublicId());

        assertNotNull(unlocked.getPublicId());
        assertEquals(diego.getId(), unlocked.getUserId());
        assertThrows(DuplicatedResourceException.class, () -> service.unlockAchievement(diego.getPublicId(), firstSession.getPublicId()));
        assertEquals(1, service.findByUser(diego.getPublicId()).size());
    }

    @Test
    void userAchievementService_ShouldUnlockByCriteriaAndSwallowRepositoryErrors() {
        UserAchievementService service = new UserAchievementService(userAchievementRepository, userRepository, achievementRepository);
        Achievement streak = Achievement.builder()
                .id(70L)
                .publicId(UUID.randomUUID())
                .name("Sequencia")
                .criteria("STREAK_7")
                .points(30)
                .build();

        when(achievementRepository.findAll())
                .thenReturn(List.of(streak))
                .thenThrow(new IllegalStateException("database unavailable"));
        when(userAchievementRepository.findByUserIdAndAchievementId(diego.getId(), streak.getId())).thenReturn(Optional.empty());
        when(userAchievementRepository.save(any(UserAchievement.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.unlockByCriteria(diego, "STREAK_7");

        verify(userAchievementRepository).save(any(UserAchievement.class));
        assertDoesNotThrow(() -> service.unlockByCriteria(diego, "STREAK_7"));
    }

    @Test
    void userAchievementService_ShouldThrowWhenUserOrAchievementIsMissing() {
        UserAchievementService service = new UserAchievementService(userAchievementRepository, userRepository, achievementRepository);
        UUID missingAchievementId = UUID.randomUUID();

        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.unlockAchievement(diego.getPublicId(), missingAchievementId));
    }

    private GroupMember member(User user, GroupMemberRole role, GroupMemberStatus status) {
        return GroupMember.builder()
                .id(user.getId() + 100)
                .publicId(UUID.randomUUID())
                .groupId(group.getId())
                .userId(user.getId())
                .role(role)
                .status(status)
                .joinedAt(LocalDateTime.now().minusDays(2))
                .build();
    }

    private StudySession session(User user, StudySessionStatus status, int minutes, LocalDate studyDate, LocalDateTime createdAt) {
        return StudySession.builder()
                .publicId(UUID.randomUUID())
                .userId(user.getId())
                .groupId(group.getId())
                .subjectId(quality.getId())
                .status(status)
                .studyMinutes(minutes)
                .focusLevel(8)
                .difficulty(Difficulty.MEDIUM)
                .studyDate(studyDate)
                .createdAt(createdAt)
                .build();
    }

    private GroupMessage message(User author, String content) {
        return GroupMessage.builder()
                .id(author.getId() + 200)
                .publicId(UUID.randomUUID())
                .groupId(group.getId())
                .userId(author.getId())
                .content(content)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
