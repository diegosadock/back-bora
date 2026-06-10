package com.studyrats.domain.repository;

import com.studyrats.domain.model.studysession.StudySession;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudySessionRepository {
    StudySession save(StudySession studySession);
    Optional<StudySession> findByPublicId(UUID publicId);
    Optional<StudySession> findById(Long id);
    List<StudySession> findAll();
    List<StudySession> findByUserId(Long userId);
    List<StudySession> findBySubjectId(Long subjectId);
    List<StudySession> findByGroupId(Long groupId);
    List<StudySession> findByGroupIdAndUserId(Long groupId, Long userId);
    void delete(StudySession studySession);
}
