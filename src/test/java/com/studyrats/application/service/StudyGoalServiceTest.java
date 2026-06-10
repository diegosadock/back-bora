package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygoal.StudyGoal;
import com.studyrats.domain.model.studygoal.StudyGoalStatus;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGoalRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.SubjectRepository;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudyGoalServiceTest {

    @Mock private StudyGoalRepository studyGoalRepository;
    @Mock private UserRepository userRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private StudyGroupRepository studyGroupRepository;
    @Mock private GroupMemberRepository groupMemberRepository;

    private StudyGoalService service;
    private User user;
    private Subject subject;
    private StudyGroup group;

    @BeforeEach
    void setUp() {
        service = new StudyGoalService(studyGoalRepository, userRepository, subjectRepository, studyGroupRepository, groupMemberRepository);
        user = User.builder().id(1L).publicId(UUID.randomUUID()).name("Diego").build();
        subject = Subject.builder().id(2L).publicId(UUID.randomUUID()).name("Qualidade").build();
        group = StudyGroup.builder().id(3L).publicId(UUID.randomUUID()).name("Squad").build();
    }

    @Test
    void create_ShouldPersistPersonalGoalWithSubject() {
        StudyGoal goal = validGoal();
        when(userRepository.findByPublicId(user.getPublicId())).thenReturn(Optional.of(user));
        when(subjectRepository.findByPublicId(subject.getPublicId())).thenReturn(Optional.of(subject));
        when(studyGoalRepository.save(any(StudyGoal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudyGoal saved = service.create(user.getPublicId(), subject.getPublicId(), goal);

        assertEquals(user.getId(), saved.getUserId());
        assertEquals(subject.getId(), saved.getSubjectId());
        assertNull(saved.getGroupId());
        assertNotNull(saved.getPublicId());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
    }

    @Test
    void createInGroup_ShouldPersistGroupGoalWhenMemberIsActive() {
        StudyGoal goal = validGoal();
        when(userRepository.findByPublicId(user.getPublicId())).thenReturn(Optional.of(user));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(subjectRepository.findByPublicId(subject.getPublicId())).thenReturn(Optional.of(subject));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())).thenReturn(Optional.of(activeMember()));
        when(studyGoalRepository.save(any(StudyGoal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudyGoal saved = service.createInGroup(user.getPublicId(), group.getPublicId(), subject.getPublicId(), goal);

        assertEquals(group.getId(), saved.getGroupId());
        assertEquals(user.getId(), saved.getUserId());
        assertEquals(subject.getId(), saved.getSubjectId());
    }

    @Test
    void createInGroup_ShouldRejectRemovedMemberAndInvalidGoal() {
        when(userRepository.findByPublicId(user.getPublicId())).thenReturn(Optional.of(user));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId()))
                .thenReturn(Optional.of(member(GroupMemberStatus.REMOVED)));

        assertThrows(BusinessException.class, () -> service.createInGroup(user.getPublicId(), group.getPublicId(), subject.getPublicId(), validGoal()));
        verify(studyGoalRepository, never()).save(any());
    }

    @Test
    void validateGoal_ShouldRejectNonPositiveTargetAndEndBeforeStart() {
        when(userRepository.findByPublicId(user.getPublicId())).thenReturn(Optional.of(user));

        StudyGoal zeroMinutes = validGoal();
        zeroMinutes.setTargetMinutes(0);
        assertThrows(BusinessException.class, () -> service.create(user.getPublicId(), null, zeroMinutes));

        StudyGoal invertedDates = validGoal();
        invertedDates.setStartDate(LocalDate.of(2026, 6, 10));
        invertedDates.setEndDate(LocalDate.of(2026, 6, 9));
        assertThrows(BusinessException.class, () -> service.create(user.getPublicId(), null, invertedDates));
    }

    @Test
    void queryMethods_ShouldReturnRepositoryData() {
        StudyGoal personal = validGoal();
        personal.setGroupId(null);
        StudyGoal groupGoal = validGoal();
        groupGoal.setGroupId(group.getId());
        when(userRepository.findByPublicId(user.getPublicId())).thenReturn(Optional.of(user));
        when(studyGroupRepository.findByPublicId(group.getPublicId())).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())).thenReturn(Optional.of(activeMember()));
        when(studyGoalRepository.findByGroupId(group.getId())).thenReturn(List.of(groupGoal));
        when(studyGoalRepository.findByUserId(user.getId())).thenReturn(List.of(personal, groupGoal));
        when(studyGoalRepository.findAll()).thenReturn(List.of(personal, groupGoal));

        assertEquals(1, service.findGroupGoals(user.getPublicId(), group.getPublicId()).size());
        assertEquals(1, service.findPersonalGoals(user.getPublicId()).size());
        assertEquals(2, service.findByUser(user.getPublicId()).size());
        assertEquals(2, service.findAll().size());
    }

    @Test
    void updateAndDelete_ShouldModifyExistingGoal() {
        UUID goalPublicId = UUID.randomUUID();
        StudyGoal existing = validGoal();
        existing.setPublicId(goalPublicId);
        StudyGoal updates = validGoal();
        updates.setTitle("Meta atualizada");
        updates.setStatus(StudyGoalStatus.COMPLETED);
        when(studyGoalRepository.findByPublicId(goalPublicId)).thenReturn(Optional.of(existing));
        when(subjectRepository.findByPublicId(subject.getPublicId())).thenReturn(Optional.of(subject));
        when(studyGoalRepository.save(existing)).thenReturn(existing);

        StudyGoal saved = service.update(goalPublicId, subject.getPublicId(), updates);

        assertEquals("Meta atualizada", saved.getTitle());
        assertEquals(StudyGoalStatus.COMPLETED, saved.getStatus());
        assertEquals(subject.getId(), saved.getSubjectId());

        service.delete(goalPublicId);
        verify(studyGoalRepository).delete(existing);
    }

    @Test
    void findByPublicId_ShouldThrowWhenMissing() {
        UUID missing = UUID.randomUUID();
        when(studyGoalRepository.findByPublicId(missing)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findByPublicId(missing));
    }

    private GroupMember activeMember() {
        return member(GroupMemberStatus.ACTIVE);
    }

    private GroupMember member(GroupMemberStatus status) {
        return GroupMember.builder().groupId(group.getId()).userId(user.getId()).status(status).build();
    }

    private StudyGoal validGoal() {
        return StudyGoal.builder()
                .title("Fechar A3")
                .targetMinutes(300)
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 6, 10))
                .status(StudyGoalStatus.ACTIVE)
                .build();
    }
}
