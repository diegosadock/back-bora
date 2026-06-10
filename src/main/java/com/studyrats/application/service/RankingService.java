package com.studyrats.application.service;

import com.studyrats.application.dto.RankingDto;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RankingService {

    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;

    public List<RankingDto> getGlobalRanking() {
        List<User> users = userRepository.findAll();
        List<StudySession> sessions = studySessionRepository.findAll();

        Map<Long, Long> userMinutesMap = sessions.stream()
                .filter(s -> s.getStatus() == StudySessionStatus.COMPLETED)
                .collect(Collectors.groupingBy(
                        StudySession::getUserId,
                        Collectors.summingLong(StudySession::getStudyMinutes)
                ));

        return users.stream()
                .map(u -> RankingDto.builder()
                        .userPublicId(u.getPublicId())
                        .userName(u.getName())
                        .country(u.getCountry())
                        .course(u.getCourse())
                        .totalMinutes(userMinutesMap.getOrDefault(u.getId(), 0L))
                        .build())
                .sorted((r1, r2) -> r2.getTotalMinutes().compareTo(r1.getTotalMinutes()))
                .collect(Collectors.toList());
    }
}
