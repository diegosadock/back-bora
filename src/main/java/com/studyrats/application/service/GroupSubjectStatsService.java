package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.SubjectRepository;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.interfaces.rest.dto.studygroup.GroupSubjectStatsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupSubjectStatsService {

    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;
    private final SubjectRepository subjectRepository;

    public List<GroupSubjectStatsResponse> getMostStudiedSubjects(UUID authUserPublicId, UUID groupPublicId) {
        User authUser = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(group.getId(), authUser.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (member.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member");
        }

        List<StudySession> sessions = studySessionRepository.findByGroupId(group.getId());
        
        Map<Long, SubjectStatsAccumulator> statsMap = new HashMap<>();

        for (StudySession session : sessions) {
            if (session.getStatus() != StudySessionStatus.COMPLETED) {
                continue;
            }

            Long subjectId = session.getSubjectId();
            SubjectStatsAccumulator acc = statsMap.computeIfAbsent(subjectId, id -> new SubjectStatsAccumulator());
            acc.totalMinutes += session.getStudyMinutes() != null ? session.getStudyMinutes() : 0;
            acc.totalSessions++;
            if (session.getFocusLevel() != null) {
                acc.totalFocus += session.getFocusLevel();
                acc.focusCount++;
            }
        }

        List<GroupSubjectStatsResponse> responses = new ArrayList<>();

        for (Map.Entry<Long, SubjectStatsAccumulator> entry : statsMap.entrySet()) {
            Long subjectId = entry.getKey();
            SubjectStatsAccumulator acc = entry.getValue();

            Subject subject = subjectRepository.findById(subjectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

            Double averageFocus = acc.focusCount > 0 ? (double) acc.totalFocus / acc.focusCount : 0.0;
            // Round to 1 decimal place
            averageFocus = Math.round(averageFocus * 10.0) / 10.0;
            
            Double totalHours = acc.totalMinutes / 60.0;
            totalHours = Math.round(totalHours * 10.0) / 10.0;

            responses.add(GroupSubjectStatsResponse.builder()
                    .subjectPublicId(subject.getPublicId())
                    .subjectName(subject.getName())
                    .category(subject.getCategory())
                    .totalMinutes(acc.totalMinutes)
                    .totalHours(totalHours)
                    .totalSessions(acc.totalSessions)
                    .averageFocus(averageFocus)
                    .build());
        }

        // Sort by total minutes DESC
        responses.sort((a, b) -> b.getTotalMinutes().compareTo(a.getTotalMinutes()));

        return responses;
    }

    private static class SubjectStatsAccumulator {
        int totalMinutes = 0;
        int totalSessions = 0;
        int totalFocus = 0;
        int focusCount = 0;
    }
}
