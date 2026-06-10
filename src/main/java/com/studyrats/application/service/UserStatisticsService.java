package com.studyrats.application.service;

import com.studyrats.application.dto.UserStatisticsDto;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.domain.repository.SubjectRepository;
import com.studyrats.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserStatisticsService {

    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;
    private final SubjectRepository subjectRepository;

    public UserStatisticsDto getUserStatistics(UUID userPublicId) {
        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<StudySession> sessions = studySessionRepository.findByUserId(user.getId());

        long totalSessions = sessions.size();

        List<StudySession> completedSessions = sessions.stream()
                .filter(s -> s.getStatus() == StudySessionStatus.COMPLETED)
                .toList();

        long totalMinutes = completedSessions.stream()
                .mapToLong(StudySession::getStudyMinutes)
                .sum();

        double totalHours = totalMinutes / 60.0;

        double averageFocus = completedSessions.stream()
                .filter(s -> s.getFocusLevel() != null)
                .mapToDouble(StudySession::getFocusLevel)
                .average()
                .orElse(0.0);

        String mostStudiedSubjectName = "None";
        if (!completedSessions.isEmpty()) {
            Map<Long, Long> subjectMinutesMap = completedSessions.stream()
                    .collect(Collectors.groupingBy(
                            StudySession::getSubjectId,
                            Collectors.summingLong(StudySession::getStudyMinutes)
                    ));

            Optional<Map.Entry<Long, Long>> maxEntry = subjectMinutesMap.entrySet().stream()
                    .max(Map.Entry.comparingByValue());

            if (maxEntry.isPresent()) {
                Long subjectId = maxEntry.get().getKey();
                mostStudiedSubjectName = subjectRepository.findById(subjectId)
                        .map(Subject::getName)
                        .orElse("Unknown Subject");
            }
        }

        return UserStatisticsDto.builder()
                .userPublicId(user.getPublicId())
                .userName(user.getName())
                .totalSessions(totalSessions)
                .totalMinutes(totalMinutes)
                .totalHours(totalHours)
                .averageFocus(averageFocus)
                .mostStudiedSubject(mostStudiedSubjectName)
                .build();
    }
}
