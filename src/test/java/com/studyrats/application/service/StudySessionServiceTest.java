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
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.SubjectRepository;
import com.studyrats.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudySessionServiceTest {

    @Mock
    private StudySessionRepository studySessionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private StudyGroupRepository studyGroupRepository;

    @Mock
    private GroupMemberRepository groupMemberRepository;

    @Mock
    private UserAchievementService userAchievementService;

    private StudySessionService service;
    private UUID userPublicId;
    private UUID groupPublicId;
    private UUID subjectPublicId;
    private User user;
    private StudyGroup group;
    private Subject subject;

    @BeforeEach
    void setUp() {
        service = new StudySessionService(
                studySessionRepository,
                userRepository,
                subjectRepository,
                studyGroupRepository,
                groupMemberRepository,
                userAchievementService
        );
        userPublicId = UUID.randomUUID();
        groupPublicId = UUID.randomUUID();
        subjectPublicId = UUID.randomUUID();
        user = User.builder().id(10L).publicId(userPublicId).name("Diego").build();
        group = StudyGroup.builder().id(20L).publicId(groupPublicId).name("Squad A3").build();
        subject = Subject.builder().id(30L).publicId(subjectPublicId).name("Qualidade").build();
    }

    @Test
    void create_ShouldPersistValidIndividualSession() {
        StudySession session = validSession(StudySessionStatus.PLANNED, 7, 50);
        when(userRepository.findByPublicId(userPublicId)).thenReturn(Optional.of(user));
        when(subjectRepository.findByPublicId(subjectPublicId)).thenReturn(Optional.of(subject));
        when(studySessionRepository.save(any(StudySession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudySession saved = service.create(userPublicId, subjectPublicId, session);

        assertEquals(user.getId(), saved.getUserId());
        assertEquals(subject.getId(), saved.getSubjectId());
        assertNotNull(saved.getPublicId());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        verify(studySessionRepository).save(session);
        verify(userAchievementService, never()).unlockByCriteria(any(), any());
    }

    @Test
    void create_ShouldRejectInvalidMinutesAndFocusLevel() {
        when(userRepository.findByPublicId(userPublicId)).thenReturn(Optional.of(user));
        when(subjectRepository.findByPublicId(subjectPublicId)).thenReturn(Optional.of(subject));

        assertThrows(BusinessException.class, () -> service.create(userPublicId, subjectPublicId, validSession(StudySessionStatus.PLANNED, 5, 0)));
        assertThrows(BusinessException.class, () -> service.create(userPublicId, subjectPublicId, validSession(StudySessionStatus.PLANNED, 11, 30)));
        verify(studySessionRepository, never()).save(any());
    }

    @Test
    void createInGroup_ShouldRejectInactiveMember() {
        when(userRepository.findByPublicId(userPublicId)).thenReturn(Optional.of(user));
        when(studyGroupRepository.findByPublicId(groupPublicId)).thenReturn(Optional.of(group));
        when(subjectRepository.findByPublicId(subjectPublicId)).thenReturn(Optional.of(subject));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId()))
                .thenReturn(Optional.of(GroupMember.builder()
                        .groupId(group.getId())
                        .userId(user.getId())
                        .role(GroupMemberRole.MEMBER)
                        .status(GroupMemberStatus.REMOVED)
                        .build()));

        assertThrows(BusinessException.class, () -> service.createInGroup(userPublicId, groupPublicId, subjectPublicId, validSession(StudySessionStatus.COMPLETED, 8, 60)));
        verify(studySessionRepository, never()).save(any());
    }

    @Test
    void createInGroup_ShouldUnlockAchievementsForCompletedSession() {
        StudySession session = validSession(StudySessionStatus.COMPLETED, 10, 90);
        when(userRepository.findByPublicId(userPublicId)).thenReturn(Optional.of(user));
        when(studyGroupRepository.findByPublicId(groupPublicId)).thenReturn(Optional.of(group));
        when(subjectRepository.findByPublicId(subjectPublicId)).thenReturn(Optional.of(subject));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId()))
                .thenReturn(Optional.of(GroupMember.builder()
                        .groupId(group.getId())
                        .userId(user.getId())
                        .role(GroupMemberRole.MEMBER)
                        .status(GroupMemberStatus.ACTIVE)
                        .build()));
        when(studySessionRepository.save(any(StudySession.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(studySessionRepository.findByUserId(user.getId())).thenReturn(List.of(
                completed(60, 7, subject.getId()),
                completed(60, 8, subject.getId()),
                completed(60, 9, subject.getId()),
                completed(60, 6, subject.getId()),
                session
        ));

        StudySession saved = service.createInGroup(userPublicId, groupPublicId, subjectPublicId, session);

        assertEquals(group.getId(), saved.getGroupId());
        assertEquals(subject.getId(), saved.getSubjectId());
        verify(userAchievementService).unlockByCriteria(user, "FIRST_STUDY_SESSION");
        verify(userAchievementService).unlockByCriteria(user, "FOCUS_LEVEL_10");
        verify(userAchievementService).unlockByCriteria(user, "FIVE_STUDY_SESSIONS");
        verify(userAchievementService).unlockByCriteria(user, "TOTAL_300_MINUTES");
        verify(userAchievementService).unlockByCriteria(user, "SUBJECT_180_MINUTES");
    }

    @Test
    void update_ShouldModifyExistingSessionAndTriggerAchievementsWhenCompleted() {
        UUID sessionPublicId = UUID.randomUUID();
        StudySession existing = validSession(StudySessionStatus.PLANNED, 5, 30);
        existing.setId(99L);
        existing.setPublicId(sessionPublicId);
        existing.setUserId(user.getId());
        existing.setSubjectId(99L);
        StudySession updates = validSession(StudySessionStatus.COMPLETED, 9, 80);

        when(studySessionRepository.findByPublicId(sessionPublicId)).thenReturn(Optional.of(existing));
        when(subjectRepository.findByPublicId(subjectPublicId)).thenReturn(Optional.of(subject));
        when(studySessionRepository.save(existing)).thenReturn(existing);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(studySessionRepository.findByUserId(user.getId())).thenReturn(List.of(existing));

        StudySession saved = service.update(sessionPublicId, subjectPublicId, updates);

        assertEquals(subject.getId(), saved.getSubjectId());
        assertEquals("Teste de sistema", saved.getTopic());
        assertEquals(StudySessionStatus.COMPLETED, saved.getStatus());
        assertNotNull(saved.getUpdatedAt());
        verify(userAchievementService).unlockByCriteria(user, "FIRST_STUDY_SESSION");
    }

    @Test
    void findAndDeleteMethods_ShouldDelegateToRepositories() {
        UUID sessionPublicId = UUID.randomUUID();
        StudySession session = validSession(StudySessionStatus.PLANNED, 4, 25);
        session.setPublicId(sessionPublicId);
        when(studySessionRepository.findByPublicId(sessionPublicId)).thenReturn(Optional.of(session));
        when(studySessionRepository.findAll()).thenReturn(List.of(session));
        when(userRepository.findByPublicId(userPublicId)).thenReturn(Optional.of(user));
        when(subjectRepository.findByPublicId(subjectPublicId)).thenReturn(Optional.of(subject));
        when(studyGroupRepository.findByPublicId(groupPublicId)).thenReturn(Optional.of(group));
        when(studySessionRepository.findByUserId(user.getId())).thenReturn(List.of(session));
        when(studySessionRepository.findBySubjectId(subject.getId())).thenReturn(List.of(session));
        when(studySessionRepository.findByGroupId(group.getId())).thenReturn(List.of(session));
        when(studySessionRepository.findByGroupIdAndUserId(group.getId(), user.getId())).thenReturn(List.of(session));

        assertEquals(session, service.findByPublicId(sessionPublicId));
        assertEquals(1, service.findAll().size());
        assertEquals(1, service.findByUser(userPublicId).size());
        assertEquals(1, service.findBySubject(subjectPublicId).size());
        assertEquals(1, service.findByGroup(groupPublicId).size());
        assertEquals(1, service.findMineInGroup(userPublicId, groupPublicId).size());

        service.delete(sessionPublicId);

        ArgumentCaptor<StudySession> captor = ArgumentCaptor.forClass(StudySession.class);
        verify(studySessionRepository).delete(captor.capture());
        assertEquals(sessionPublicId, captor.getValue().getPublicId());
    }

    @Test
    void findByPublicId_ShouldThrowWhenMissing() {
        UUID missing = UUID.randomUUID();
        when(studySessionRepository.findByPublicId(missing)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> service.findByPublicId(missing));

        assertTrue(exception.getMessage().contains("Study session not found"));
    }

    private StudySession validSession(StudySessionStatus status, Integer focusLevel, Integer minutes) {
        return StudySession.builder()
                .topic("Teste de sistema")
                .studyMinutes(minutes)
                .focusLevel(focusLevel)
                .difficulty(Difficulty.MEDIUM)
                .status(status)
                .studyDate(LocalDate.of(2026, 6, 9))
                .notes("A3")
                .build();
    }

    private StudySession completed(Integer minutes, Integer focusLevel, Long subjectId) {
        StudySession session = validSession(StudySessionStatus.COMPLETED, focusLevel, minutes);
        session.setUserId(user.getId());
        session.setSubjectId(subjectId);
        return session;
    }
}
