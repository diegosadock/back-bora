package com.studyrats.domain.repository;

import com.studyrats.domain.model.studygoal.StudyGoal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudyGoalRepository {
    StudyGoal save(StudyGoal studyGoal);
    Optional<StudyGoal> findByPublicId(UUID publicId);
    Optional<StudyGoal> findById(Long id);
    List<StudyGoal> findAll();
    List<StudyGoal> findByUserId(Long userId);
    List<StudyGoal> findByGroupId(Long groupId);
    List<StudyGoal> findByUserIdAndGroupId(Long userId, Long groupId);
    void delete(StudyGoal studyGoal);
}
