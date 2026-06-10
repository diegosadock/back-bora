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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupActivityService {

    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;
    private final SubjectRepository subjectRepository;

    public List<GroupActivityResponse> getGroupFeed(UUID authUserPublicId, UUID groupPublicId) {
        User user = userRepository.findByPublicId(authUserPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        StudyGroup group = studyGroupRepository.findByPublicId(groupPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        GroupMember currentMember = groupMemberRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseThrow(() -> new BusinessException("User is not a member of this group"));

        if (currentMember.getStatus() != GroupMemberStatus.ACTIVE) {
            throw new BusinessException("User is not an active member of this group");
        }

        List<GroupActivityResponse> feed = new ArrayList<>();

        // 1. Gather recent sessions (only COMPLETED ones represent activity)
        List<StudySession> sessions = studySessionRepository.findByGroupId(group.getId());
        for (StudySession session : sessions) {
            if (session.getStatus() != StudySessionStatus.COMPLETED) {
                continue;
            }
            User sessionUser = userRepository.findById(session.getUserId()).orElse(null);
            Subject subject = session.getSubjectId() != null ? subjectRepository.findById(session.getSubjectId()).orElse(null) : null;

            String userName = sessionUser != null ? sessionUser.getName() : "Usuário";
            String subjectName = subject != null ? subject.getName() : "estudos";

            LocalDateTime createdAt = session.getCreatedAt() != null ? session.getCreatedAt() : LocalDateTime.now();

            feed.add(GroupActivityResponse.builder()
                    .type("STUDY_SESSION_CREATED")
                    .userPublicId(sessionUser != null ? sessionUser.getPublicId() : null)
                    .userName(userName)
                    .subjectName(subjectName)
                    .studyMinutes(session.getStudyMinutes())
                    .message(userName + " estudou " + subjectName + " por " + session.getStudyMinutes() + " minutos")
                    .createdAt(createdAt)
                    .build());
        }

        // 2. Gather member joins
        List<GroupMember> members = groupMemberRepository.findByGroupId(group.getId());
        for (GroupMember member : members) {
            if (member.getStatus() != GroupMemberStatus.ACTIVE) {
                continue;
            }
            User memberUser = userRepository.findById(member.getUserId()).orElse(null);
            if (memberUser == null) continue;

            LocalDateTime joinedAt = member.getJoinedAt() != null ? member.getJoinedAt() : LocalDateTime.now();

            feed.add(GroupActivityResponse.builder()
                    .type("MEMBER_JOINED")
                    .userPublicId(memberUser.getPublicId())
                    .userName(memberUser.getName())
                    .message(memberUser.getName() + " entrou no grupo")
                    .createdAt(joinedAt)
                    .build());
        }

        // Sort by createdAt desc and limit to 50
        return feed.stream()
                .sorted(Comparator.comparing(GroupActivityResponse::getCreatedAt).reversed())
                .limit(50)
                .collect(Collectors.toList());
    }
}
