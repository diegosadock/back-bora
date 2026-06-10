package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygoal.StudyGoal;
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
public class StudyGoalService {

    private final StudyGoalRepository studyGoalRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;

    @Transactional
    public StudyGoal createInGroup(UUID authUserPublicId, UUID groupPublicId, UUID subjectPublicId, StudyGoal goal) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        if (subjectPublicId != null) {
            Subject subject = subjectRepository.findByPublicId(subjectPublicId)
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
            goal.setSubjectId(subject.getId());
        }

        validateGoal(goal);

        goal.setUserId(user.getId());
        goal.setGroupId(group.getId());

        if (goal.getPublicId() == null) {
            goal.setPublicId(UUID.randomUUID());
        }
        goal.setCreatedAt(LocalDateTime.now());
        goal.setUpdatedAt(LocalDateTime.now());

        return studyGoalRepository.save(goal);
    }

    public List<StudyGoal> findGroupGoals(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        return studyGoalRepository.findByGroupId(group.getId());
    }

    public List<StudyGoal> findPersonalGoals(UUID authUserPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return studyGoalRepository.findByUserId(user.getId()).stream()
                .filter(g -> g.getGroupId() == null)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudyGoal create(UUID userPublicId, UUID subjectPublicId, StudyGoal goal) {
        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (subjectPublicId != null) {
            Subject subject = subjectRepository.findByPublicId(subjectPublicId)
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
            goal.setSubjectId(subject.getId());
        }

        validateGoal(goal);

        goal.setUserId(user.getId());

        if (goal.getPublicId() == null) {
            goal.setPublicId(UUID.randomUUID());
        }
        goal.setCreatedAt(LocalDateTime.now());
        goal.setUpdatedAt(LocalDateTime.now());

        return studyGoalRepository.save(goal);
    }

    public StudyGoal findByPublicId(UUID publicId) {
        return studyGoalRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Study goal not found"));
    }

    public List<StudyGoal> findAll() {
        return studyGoalRepository.findAll();
    }

    public List<StudyGoal> findByUser(UUID userPublicId) {
        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return studyGoalRepository.findByUserId(user.getId());
    }

    @Transactional
    public StudyGoal update(UUID publicId, UUID subjectPublicId, StudyGoal updatedFields) {
        StudyGoal goal = findByPublicId(publicId);

        if (subjectPublicId != null) {
            Subject subject = subjectRepository.findByPublicId(subjectPublicId)
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
            goal.setSubjectId(subject.getId());
        } else {
            goal.setSubjectId(null);
        }

        validateGoal(updatedFields);

        goal.setTitle(updatedFields.getTitle());
        goal.setTargetMinutes(updatedFields.getTargetMinutes());
        goal.setStartDate(updatedFields.getStartDate());
        goal.setEndDate(updatedFields.getEndDate());
        goal.setStatus(updatedFields.getStatus());
        goal.setUpdatedAt(LocalDateTime.now());

        return studyGoalRepository.save(goal);
    }

    @Transactional
    public void delete(UUID publicId) {
        StudyGoal goal = findByPublicId(publicId);
        studyGoalRepository.delete(goal);
    }

    private void validateGoal(StudyGoal goal) {
        if (goal.getTargetMinutes() == null || goal.getTargetMinutes() <= 0) {
            throw new BusinessException("Target minutes must be greater than zero");
        }
        if (goal.getStartDate() != null && goal.getEndDate() != null && goal.getEndDate().isBefore(goal.getStartDate())) {
            throw new BusinessException("End date cannot be before start date");
        }
    }
}
