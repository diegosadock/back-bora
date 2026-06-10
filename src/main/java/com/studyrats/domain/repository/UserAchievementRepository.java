package com.studyrats.domain.repository;

import com.studyrats.domain.model.achievement.UserAchievement;
import java.util.List;
import java.util.Optional;

public interface UserAchievementRepository {
    UserAchievement save(UserAchievement userAchievement);
    Optional<UserAchievement> findById(Long id);
    Optional<UserAchievement> findByUserIdAndAchievementId(Long userId, Long achievementId);
    List<UserAchievement> findByUserId(Long userId);
    List<UserAchievement> findAll();
}
