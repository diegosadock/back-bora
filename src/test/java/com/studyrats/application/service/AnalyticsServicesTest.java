package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.studysession.Difficulty;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.SubjectRepository;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.interfaces.rest.dto.studygroup.GroupStatisticsResponse;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServicesTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudySessionRepository studySessionRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private StudyGroupRepository studyGroupRepository;

    @Mock
    private GroupMemberRepository groupMemberRepository;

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
                .course("Computacao")
                .build();
        ana = User.builder()
                .id(2L)
                .publicId(UUID.randomUUID())
                .name("Ana")
                .country("BR")
                .course("ADS")
                .build();
        group = StudyGroup.builder()
                .id(10L)
                .publicId(UUID.randomUUID())
                .name("Squad Bora")
                .build();
        quality = Subject.builder()
                .id(30L)
                .publicId(UUID.randomUUID())
                .name("Qualidade")
                .category("Software")
                .build();
    }

    @Test
    void rankingService_ShouldIgnoreInProgressAndSortByCompletedMinutes() {
        RankingService service = new RankingService(userRepository, studySessionRepository);
        when(userRepository.findAll()).thenReturn(List.of(diego, ana));
        when(studySessionRepository.findAll()).thenReturn(List.of(
                session(diego.getId(), null, quality.getId(), StudySessionStatus.COMPLETED, 90, 8, LocalDate.now()),
                session(diego.getId(), null, quality.getId(), StudySessionStatus.IN_PROGRESS, 500, 10, LocalDate.now()),
                session(ana.getId(), null, quality.getId(), StudySessionStatus.COMPLETED, 120, 9, LocalDate.now())
        ));

        var ranking = service.getGlobalRanking();

        assertEquals("Ana", ranking.get(0).getUserName());
        assertEquals(120L, ranking.get(0).getTotalMinutes());
        assertEquals("Diego", ranking.get(1).getUserName());
        assertEquals(90L, ranking.get(1).getTotalMinutes());
    }

    @Test
    void userStatisticsService_ShouldCountOnlyCompletedMinutesButAllSessions() {
        UserStatisticsService service = new UserStatisticsService(userRepository, studySessionRepository, subjectRepository);
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studySessionRepository.findByUserId(diego.getId())).thenReturn(List.of(
                session(diego.getId(), null, quality.getId(), StudySessionStatus.COMPLETED, 60, 8, LocalDate.now()),
                session(diego.getId(), null, quality.getId(), StudySessionStatus.IN_PROGRESS, 200, 10, LocalDate.now()),
                session(diego.getId(), null, quality.getId(), StudySessionStatus.COMPLETED, 120, null, LocalDate.now())
        ));
        when(subjectRepository.findById(quality.getId())).thenReturn(Optional.of(quality));

        var stats = service.getUserStatistics(diego.getPublicId());

        assertEquals(3L, stats.getTotalSessions());
        assertEquals(180L, stats.getTotalMinutes());
        assertEquals(3.0, stats.getTotalHours());
        assertEquals(8.0, stats.getAverageFocus());
        assertEquals("Qualidade", stats.getMostStudiedSubject());
    }

    @Test
    void groupStatisticsService_ShouldIgnoreInProgressForTotalsAndRejectInactiveMember() {
        GroupStatisticsService service = new GroupStatisticsService(
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                studySessionRepository,
                subjectRepository
        );
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId()))
                .thenReturn(Optional.of(member(diego.getId(), GroupMemberStatus.ACTIVE)));
        when(groupMemberRepository.findByGroupId(group.getId()))
                .thenReturn(List.of(member(diego.getId(), GroupMemberStatus.ACTIVE), member(ana.getId(), GroupMemberStatus.REMOVED)));
        when(studySessionRepository.findByGroupId(group.getId())).thenReturn(List.of(
                session(diego.getId(), group.getId(), quality.getId(), StudySessionStatus.COMPLETED, 90, 9, LocalDate.now()),
                session(ana.getId(), group.getId(), quality.getId(), StudySessionStatus.IN_PROGRESS, 180, 10, LocalDate.now())
        ));
        when(subjectRepository.findById(quality.getId())).thenReturn(Optional.of(quality));

        GroupStatisticsResponse stats = service.getGroupStatistics(diego.getPublicId(), group.getPublicId());

        assertEquals(1, stats.getTotalMembers());
        assertEquals(2, stats.getTotalSessions());
        assertEquals(90, stats.getTotalMinutes());
        assertEquals(1.5, stats.getTotalHours());
        assertEquals(9.0, stats.getAverageFocus());
        assertEquals("Qualidade", stats.getMostStudiedSubject());
    }

    @Test
    void groupStreakService_ShouldUseOnlyCompletedSessionsForStreak() {
        GroupStreakService service = new GroupStreakService(studyGroupRepository, groupMemberRepository, userRepository, studySessionRepository);
        LocalDate today = LocalDate.of(2026, 6, 9);

        int streak = service.calculateStreak(List.of(
                session(diego.getId(), group.getId(), quality.getId(), StudySessionStatus.COMPLETED, 30, 8, today),
                session(diego.getId(), group.getId(), quality.getId(), StudySessionStatus.COMPLETED, 30, 8, today.minusDays(1)),
                session(diego.getId(), group.getId(), quality.getId(), StudySessionStatus.IN_PROGRESS, 30, 8, today.minusDays(2))
        ), today);

        assertEquals(2, streak);
        assertEquals(0, service.calculateStreak(List.of(session(diego.getId(), group.getId(), quality.getId(), StudySessionStatus.IN_PROGRESS, 30, 8, today)), today));
    }

    @Test
    void groupSubjectStatsService_ShouldAggregateOnlyCompletedSessionsAndSortByMinutes() {
        GroupSubjectStatsService service = new GroupSubjectStatsService(
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                studySessionRepository,
                subjectRepository
        );
        Subject devops = Subject.builder().id(31L).publicId(UUID.randomUUID()).name("DevOps").category("Software").build();
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId()))
                .thenReturn(Optional.of(member(diego.getId(), GroupMemberStatus.ACTIVE)));
        when(studySessionRepository.findByGroupId(group.getId())).thenReturn(List.of(
                session(diego.getId(), group.getId(), quality.getId(), StudySessionStatus.COMPLETED, 60, 7, LocalDate.now()),
                session(diego.getId(), group.getId(), quality.getId(), StudySessionStatus.IN_PROGRESS, 999, 10, LocalDate.now()),
                session(ana.getId(), group.getId(), devops.getId(), StudySessionStatus.COMPLETED, 120, 9, LocalDate.now())
        ));
        when(subjectRepository.findById(quality.getId())).thenReturn(Optional.of(quality));
        when(subjectRepository.findById(devops.getId())).thenReturn(Optional.of(devops));

        var stats = service.getMostStudiedSubjects(diego.getPublicId(), group.getPublicId());

        assertEquals("DevOps", stats.get(0).getSubjectName());
        assertEquals(120, stats.get(0).getTotalMinutes());
        assertEquals("Qualidade", stats.get(1).getSubjectName());
        assertEquals(60, stats.get(1).getTotalMinutes());
    }

    @Test
    void groupStatisticsService_ShouldRejectRemovedMember() {
        GroupStatisticsService service = new GroupStatisticsService(
                studyGroupRepository,
                groupMemberRepository,
                userRepository,
                studySessionRepository,
                subjectRepository
        );
        when(userRepository.findByPublicId(diego.getPublicId())).thenReturn(Optional.of(diego));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), diego.getId()))
                .thenReturn(Optional.of(member(diego.getId(), GroupMemberStatus.REMOVED)));

        BusinessException exception = assertThrows(BusinessException.class, () -> service.getGroupStatistics(diego.getPublicId(), group.getPublicId()));

        assertTrue(exception.getMessage().contains("active member"));
    }

    private GroupMember member(Long userId, GroupMemberStatus status) {
        return GroupMember.builder()
                .groupId(group.getId())
                .userId(userId)
                .status(status)
                .build();
    }

    private StudySession session(Long userId, Long groupId, Long subjectId, StudySessionStatus status, Integer minutes, Integer focus, LocalDate date) {
        return StudySession.builder()
                .publicId(UUID.randomUUID())
                .userId(userId)
                .groupId(groupId)
                .subjectId(subjectId)
                .status(status)
                .studyMinutes(minutes)
                .focusLevel(focus)
                .difficulty(Difficulty.MEDIUM)
                .studyDate(date)
                .createdAt(LocalDateTime.of(date.getYear(), date.getMonth(), date.getDayOfMonth(), 12, 0))
                .build();
    }
}
