package com.studyrats.infrastructure.persistence.repository;

import com.studyrats.infrastructure.persistence.entity.StudySessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaStudySessionRepository extends JpaRepository<StudySessionEntity, Long> {
    Optional<StudySessionEntity> findByPublicId(UUID publicId);
    List<StudySessionEntity> findByUserId(Long userId);
    List<StudySessionEntity> findBySubjectId(Long subjectId);
    List<StudySessionEntity> findByGroupId(Long groupId);
    List<StudySessionEntity> findByGroupIdAndUserId(Long groupId, Long userId);
}
