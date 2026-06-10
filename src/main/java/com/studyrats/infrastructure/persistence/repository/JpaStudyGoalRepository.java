package com.studyrats.infrastructure.persistence.repository;

import com.studyrats.infrastructure.persistence.entity.StudyGoalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaStudyGoalRepository extends JpaRepository<StudyGoalEntity, Long> {
    Optional<StudyGoalEntity> findByPublicId(UUID publicId);
    List<StudyGoalEntity> findByUserId(Long userId);
    List<StudyGoalEntity> findByGroupId(Long groupId);
    List<StudyGoalEntity> findByUserIdAndGroupId(Long userId, Long groupId);
}
