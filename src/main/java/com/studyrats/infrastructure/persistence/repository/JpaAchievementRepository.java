package com.studyrats.infrastructure.persistence.repository;

import com.studyrats.infrastructure.persistence.entity.AchievementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface JpaAchievementRepository extends JpaRepository<AchievementEntity, Long> {
    Optional<AchievementEntity> findByPublicId(UUID publicId);
}
