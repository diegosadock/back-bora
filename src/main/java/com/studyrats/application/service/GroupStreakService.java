package com.studyrats.application.service;

import com.studyrats.domain.exception.BusinessException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.model.studygroup.GroupMemberStatus;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.UserRepository;
import com.studyrats.interfaces.rest.dto.studygroup.GroupStreakResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupStreakService {

    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;

    public List<GroupStreakResponse> getGroupStreaks(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        List<GroupMember> activeMembers = groupMemberRepository.findByGroupId(group.getId()).stream()
                .filter(m -> m.getStatus() == GroupMemberStatus.ACTIVE)
                .collect(Collectors.toList());

        List<GroupStreakResponse> responses = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (GroupMember member : activeMembers) {
            User memberUser = userRepository.findById(member.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Member user not found"));

            List<StudySession> memberSessions = studySessionRepository.findByGroupIdAndUserId(group.getId(), memberUser.getId());
            int streakDays = calculateStreak(memberSessions, today);

            LocalDate lastStudyDate = memberSessions.stream()
                    .filter(s -> s.getStatus() == StudySessionStatus.COMPLETED)
                    .map(StudySession::getStudyDate)
                    .max(LocalDate::compareTo)
                    .orElse(null);

            responses.add(GroupStreakResponse.builder()
                    .userPublicId(memberUser.getPublicId())
                    .userName(memberUser.getName())
                    .streakDays(streakDays)
                    .lastStudyDate(lastStudyDate)
                    .build());
        }

        return responses;
    }

    public int calculateStreak(List<StudySession> sessions, LocalDate today) {
        Set<LocalDate> completedDates = sessions.stream()
                .filter(s -> s.getStatus() == StudySessionStatus.COMPLETED)
                .map(StudySession::getStudyDate)
                .collect(Collectors.toSet());

        if (completedDates.isEmpty()) {
            return 0;
        }

        int streak = 0;
        LocalDate currentDate = today;

        if (!completedDates.contains(currentDate)) {
            currentDate = currentDate.minusDays(1);
            if (!completedDates.contains(currentDate)) {
                return 0;
            }
        }

        while (completedDates.contains(currentDate)) {
            streak++;
            currentDate = currentDate.minusDays(1);
        }

        return streak;
    }
}
