package com.studyrats.domain.repository;

import com.studyrats.domain.model.achievement.Achievement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AchievementRepository {
    Achievement save(Achievement achievement);
    Optional<Achievement> findByPublicId(UUID publicId);
    Optional<Achievement> findById(Long id);
    List<Achievement> findAll();
    void delete(Achievement achievement);
}
