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
import com.studyrats.interfaces.rest.dto.studygroup.GroupActivityResponse;
import com.studyrats.interfaces.rest.dto.studygroup.GroupDashboardResponse;
import com.studyrats.interfaces.rest.dto.studygroup.GroupRankingItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupDashboardService {

    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;
    private final SubjectRepository subjectRepository;
    private final GroupStreakService groupStreakService;
    private final GroupRankingService groupRankingService;
    private final GroupActivityService groupActivityService;

    public GroupDashboardResponse getDashboard(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);

        List<StudySession> groupSessions = studySessionRepository.findByGroupId(group.getId());
        List<StudySession> completedGroupSessions = groupSessions.stream()
                .filter(s -> s.getStatus() == StudySessionStatus.COMPLETED)
                .collect(Collectors.toList());

        // 1. Calculate weekly minutes for the user and the group
        int myTotalMinutesThisWeek = completedGroupSessions.stream()
                .filter(s -> s.getUserId().equals(user.getId()))
                .filter(s -> !s.getStudyDate().isBefore(monday) && !s.getStudyDate().isAfter(today))
                .mapToInt(StudySession::getStudyMinutes)
                .sum();

        int groupTotalMinutesThisWeek = completedGroupSessions.stream()
                .filter(s -> !s.getStudyDate().isBefore(monday) && !s.getStudyDate().isAfter(today))
                .mapToInt(StudySession::getStudyMinutes)
                .sum();

        // 2. Calculate streak for current user
        List<StudySession> mySessions = studySessionRepository.findByGroupIdAndUserId(group.getId(), user.getId());
        int myStreak = groupStreakService.calculateStreak(mySessions, today);

        // 3. Get ranking preview (top 5) and find user's position
        List<GroupRankingItemResponse> ranking = groupRankingService.getGroupRanking(authUserPublicId, groupPublicId);
        List<GroupRankingItemResponse> rankingPreview = ranking.stream()
                .limit(5)
                .collect(Collectors.toList());

        int myRankingPosition = ranking.stream()
                .filter(item -> item.getUserPublicId().equals(user.getPublicId()))
                .map(GroupRankingItemResponse::getPosition)
                .findFirst()
                .orElse(0);

        // 4. Count active members today (users with any session today)
        long activeMembersToday = groupSessions.stream()
                .filter(s -> s.getStudyDate().equals(today))
                .map(StudySession::getUserId)
                .distinct()
                .count();

        // 5. Find most studied subject
        String mostStudiedSubjectName = "Nenhum";
        Map<Long, Integer> minutesBySubject = completedGroupSessions.stream()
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

        // 6. Get recent activities (top 10)
        List<GroupActivityResponse> feed = groupActivityService.getGroupFeed(authUserPublicId, groupPublicId);
        List<GroupActivityResponse> recentActivities = feed.stream()
                .limit(10)
                .collect(Collectors.toList());

        return GroupDashboardResponse.builder()
                .groupPublicId(group.getPublicId())
                .groupName(group.getName())
                .myTotalMinutesThisWeek(myTotalMinutesThisWeek)
                .groupTotalMinutesThisWeek(groupTotalMinutesThisWeek)
                .myStreak(myStreak)
                .myRankingPosition(myRankingPosition)
                .activeMembersToday((int) activeMembersToday)
                .mostStudiedSubject(mostStudiedSubjectName)
                .recentActivities(recentActivities)
                .rankingPreview(rankingPreview)
                .build();
    }
}
