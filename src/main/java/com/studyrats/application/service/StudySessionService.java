package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.SubjectRepository;
import com.studyrats.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudySessionService {

    private final StudySessionRepository studySessionRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserAchievementService userAchievementService;

    @Transactional
    public StudySession createInGroup(UUID authUserPublicId, UUID groupPublicId, UUID subjectPublicId, StudySession session) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        Subject subject = subjectRepository.findByPublicId(subjectPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        validateSession(session);

        session.setUserId(user.getId());
        session.setGroupId(group.getId());
        session.setSubjectId(subject.getId());

        if (session.getPublicId() == null) {
            session.setPublicId(UUID.randomUUID());
        }
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());

        StudySession saved = studySessionRepository.save(session);
        
        if (saved.getStatus() == com.studyrats.domain.model.studysession.StudySessionStatus.COMPLETED) {
            checkAchievements(user, saved);
        }
        
        return saved;
    }

    public List<StudySession> findByGroup(UUID groupPublicId) {
        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        return studySessionRepository.findByGroupId(group.getId());
    }

    public List<StudySession> findMineInGroup(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        return studySessionRepository.findByGroupIdAndUserId(group.getId(), user.getId());
    }

    @Transactional
    public StudySession create(UUID userPublicId, UUID subjectPublicId, StudySession session) {
        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Subject subject = subjectRepository.findByPublicId(subjectPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        validateSession(session);

        session.setUserId(user.getId());
        session.setSubjectId(subject.getId());

        if (session.getPublicId() == null) {
            session.setPublicId(UUID.randomUUID());
        }
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());

        return studySessionRepository.save(session);
    }

    public StudySession findByPublicId(UUID publicId) {
        return studySessionRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Study session not found"));
    }

    public List<StudySession> findAll() {
        return studySessionRepository.findAll();
    }

    public List<StudySession> findByUser(UUID userPublicId) {
        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return studySessionRepository.findByUserId(user.getId());
    }

    public List<StudySession> findBySubject(UUID subjectPublicId) {
        Subject subject = subjectRepository.findByPublicId(subjectPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        return studySessionRepository.findBySubjectId(subject.getId());
    }

    @Transactional
    public StudySession update(UUID publicId, UUID subjectPublicId, StudySession updatedFields) {
        StudySession session = findByPublicId(publicId);
        Subject subject = subjectRepository.findByPublicId(subjectPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        validateSession(updatedFields);

        session.setSubjectId(subject.getId());
        session.setTopic(updatedFields.getTopic());
        session.setStudyMinutes(updatedFields.getStudyMinutes());
        session.setFocusLevel(updatedFields.getFocusLevel());
        session.setDifficulty(updatedFields.getDifficulty());
        session.setStatus(updatedFields.getStatus());
        session.setStudyDate(updatedFields.getStudyDate());
        session.setNotes(updatedFields.getNotes());
        session.setUpdatedAt(LocalDateTime.now());

        StudySession saved = studySessionRepository.save(session);
        
        if (saved.getStatus() == com.studyrats.domain.model.studysession.StudySessionStatus.COMPLETED) {
            User user = userRepository.findById(saved.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            checkAchievements(user, saved);
        }
        
        return saved;
    }

    @Transactional
    public void delete(UUID publicId) {
        StudySession session = findByPublicId(publicId);
        studySessionRepository.delete(session);
    }

    private void validateSession(StudySession session) {
        if (session.getStudyMinutes() == null || session.getStudyMinutes() <= 0) {
            throw new BusinessException("Study minutes must be greater than zero");
        }
        if (session.getFocusLevel() != null && (session.getFocusLevel() < 1 || session.getFocusLevel() > 10)) {
            throw new BusinessException("Focus level must be between 1 and 10");
        }
    }

    private void checkAchievements(User user, StudySession session) {
        userAchievementService.unlockByCriteria(user, "FIRST_STUDY_SESSION");
        
        if (session.getFocusLevel() != null && session.getFocusLevel() >= 10) {
            userAchievementService.unlockByCriteria(user, "FOCUS_LEVEL_10");
        }
        
        List<StudySession> allSessions = studySessionRepository.findByUserId(user.getId());
        
        if (allSessions.size() >= 5) {
            userAchievementService.unlockByCriteria(user, "FIVE_STUDY_SESSIONS");
        }
        
        int totalMinutes = allSessions.stream()
                .filter(s -> s.getStatus() == com.studyrats.domain.model.studysession.StudySessionStatus.COMPLETED)
                .mapToInt(s -> s.getStudyMinutes() != null ? s.getStudyMinutes() : 0)
                .sum();
                
        if (totalMinutes >= 300) {
            userAchievementService.unlockByCriteria(user, "TOTAL_300_MINUTES");
        }
        
        int subjectMinutes = allSessions.stream()
                .filter(s -> s.getStatus() == com.studyrats.domain.model.studysession.StudySessionStatus.COMPLETED)
                .filter(s -> s.getSubjectId().equals(session.getSubjectId()))
                .mapToInt(s -> s.getStudyMinutes() != null ? s.getStudyMinutes() : 0)
                .sum();
                
        if (subjectMinutes >= 180) {
            userAchievementService.unlockByCriteria(user, "SUBJECT_180_MINUTES");
        }
    }
}
