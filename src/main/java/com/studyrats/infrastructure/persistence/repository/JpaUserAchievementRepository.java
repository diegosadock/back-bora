package com.studyrats.infrastructure.persistence.repository;

import com.studyrats.infrastructure.persistence.entity.UserAchievementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface JpaUserAchievementRepository extends JpaRepository<UserAchievementEntity, Long> {
    Optional<UserAchievementEntity> findByUserIdAndAchievementId(Long userId, Long achievementId);
    List<UserAchievementEntity> findByUserId(Long userId);
}
