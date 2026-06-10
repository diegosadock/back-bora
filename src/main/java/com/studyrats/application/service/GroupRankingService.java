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
import com.studyrats.interfaces.rest.dto.studygroup.GroupRankingItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupRankingService {

    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;
    private final GroupStreakService groupStreakService;

    public List<GroupRankingItemResponse> getGroupRanking(UUID authUserPublicId, UUID groupPublicId) {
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

        List<GroupRankingItemResponse> rankingItems = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (GroupMember member : activeMembers) {
            User memberUser = userRepository.findById(member.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Member user not found"));

            List<StudySession> memberSessions = studySessionRepository.findByGroupIdAndUserId(group.getId(), memberUser.getId());

            int totalMinutes = memberSessions.stream()
                    .filter(s -> s.getStatus() == StudySessionStatus.COMPLETED)
                    .mapToInt(StudySession::getStudyMinutes)
                    .sum();

            double totalHours = BigDecimal.valueOf(totalMinutes / 60.0)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();

            int streakDays = groupStreakService.calculateStreak(memberSessions, today);

            rankingItems.add(GroupRankingItemResponse.builder()
                    .userPublicId(memberUser.getPublicId())
                    .userName(memberUser.getName())
                    .country(memberUser.getCountry())
                    .course(memberUser.getCourse())
                    .totalMinutes(totalMinutes)
                    .totalHours(totalHours)
                    .streakDays(streakDays)
                    .build());
        }

        // Sort descending by totalMinutes
        rankingItems.sort(Comparator.comparing(GroupRankingItemResponse::getTotalMinutes).reversed());

        // Assign positions
        for (int i = 0; i < rankingItems.size(); i++) {
            rankingItems.get(i).setPosition(i + 1);
        }

        return rankingItems;
    }
}
