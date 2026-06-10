package com.studyrats.application.service;

import com.studyrats.domain.exception.DuplicatedResourceException;
import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.domain.model.achievement.UserAchievement;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.AchievementRepository;
import com.studyrats.domain.repository.UserAchievementRepository;
import com.studyrats.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class UserAchievementService {

    private final UserAchievementRepository userAchievementRepository;
    private final UserRepository userRepository;
    private final AchievementRepository achievementRepository;

    @Transactional
    public UserAchievement unlockAchievement(UUID userPublicId, UUID achievementPublicId) {
        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Achievement achievement = achievementRepository.findByPublicId(achievementPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("Achievement not found"));

        userAchievementRepository.findByUserIdAndAchievementId(user.getId(), achievement.getId())
                .ifPresent(ua -> {
                    throw new DuplicatedResourceException("User already unlocked this achievement");
                });

        UserAchievement userAchievement = UserAchievement.builder()
                .publicId(UUID.randomUUID())
                .userId(user.getId())
                .achievementId(achievement.getId())
                .unlockedAt(LocalDateTime.now())
                .build();

        return userAchievementRepository.save(userAchievement);
    }

    @Transactional
    public void unlockByCriteria(User user, String criteria) {
        try {
            List<Achievement> all = achievementRepository.findAll();
            Achievement achievement = all.stream()
                    .filter(a -> criteria.equals(a.getCriteria()))
                    .findFirst()
                    .orElse(null);
                    
            if (achievement != null) {
                userAchievementRepository.findByUserIdAndAchievementId(user.getId(), achievement.getId())
                        .ifPresentOrElse(
                                ua -> {}, // already unlocked
                                () -> {
                                    UserAchievement userAchievement = UserAchievement.builder()
                                            .publicId(UUID.randomUUID())
                                            .userId(user.getId())
                                            .achievementId(achievement.getId())
                                            .unlockedAt(LocalDateTime.now())
                                            .build();
                                    userAchievementRepository.save(userAchievement);
                                    log.info("Unlocked achievement {} for user {}", criteria, user.getId());
                                }
                        );
            }
        } catch (Exception e) {
            log.error("Failed to unlock achievement {}", criteria, e);
        }
    }

    public List<UserAchievement> findByUser(UUID userPublicId) {
        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userAchievementRepository.findByUserId(user.getId());
    }
}
