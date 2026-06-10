package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.SubjectRepository;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.interfaces.rest.dto.studygroup.GroupStatisticsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupStatisticsService {

    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;
    private final SubjectRepository subjectRepository;

    public GroupStatisticsResponse getGroupStatistics(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        long activeMembersCount = groupMemberRepository.findByGroupId(group.getId()).stream()
                .filter(m -> m.getStatus() == GroupMemberStatus.ACTIVE)
                .count();

        List<StudySession> sessions = studySessionRepository.findByGroupId(group.getId());

        List<StudySession> completedSessions = sessions.stream()
                .filter(s -> s.getStatus() == StudySessionStatus.COMPLETED)
                .collect(Collectors.toList());

        int totalSessions = sessions.size();
        int totalMinutes = completedSessions.stream().mapToInt(StudySession::getStudyMinutes).sum();
        double totalHours = BigDecimal.valueOf(totalMinutes / 60.0)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        double averageFocus = 0.0;
        if (!completedSessions.isEmpty()) {
            double focusSum = completedSessions.stream()
                    .filter(s -> s.getFocusLevel() != null)
                    .mapToInt(StudySession::getFocusLevel)
                    .sum();
            long focusCount = completedSessions.stream()
                    .filter(s -> s.getFocusLevel() != null)
                    .count();
            if (focusCount > 0) {
                averageFocus = BigDecimal.valueOf(focusSum / focusCount)
                        .setScale(1, RoundingMode.HALF_UP)
                        .doubleValue();
            }
        }

        String mostStudiedSubjectName = "Nenhum";
        Map<Long, Integer> minutesBySubject = completedSessions.stream()
                .filter(s -> s.getSubjectId() != null)
                .collect(Collectors.groupingBy(StudySession::getSubjectId, Collectors.summingInt(StudySession::getStudyMinutes)));

        Long mostStudiedSubjectId = minutesBySubject.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        if (mostStudiedSubjectId != null) {
            mostStudiedSubjectName = subjectRepository.findById(mostStudiedSubjectId)
                    .map(Subject::getName)
                    .orElse("Desconhecido");
        }

        return GroupStatisticsResponse.builder()
                .groupPublicId(group.getPublicId())
                .groupName(group.getName())
                .totalMembers((int) activeMembersCount)
                .totalSessions(totalSessions)
                .totalMinutes(totalMinutes)
                .totalHours(totalHours)
                .averageFocus(averageFocus)
                .mostStudiedSubject(mostStudiedSubjectName)
                .build();
    }
}
