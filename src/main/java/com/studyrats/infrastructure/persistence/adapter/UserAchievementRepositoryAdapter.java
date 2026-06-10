package com.studyrats.infrastructure.persistence.adapter;

import com.studyrats.domain.model.achievement.UserAchievement;
import com.studyrats.domain.repository.UserAchievementRepository;
import com.studyrats.infrastructure.persistence.entity.UserAchievementEntity;
import com.studyrats.infrastructure.persistence.mapper.UserAchievementPersistenceMapper;
import com.studyrats.infrastructure.persistence.repository.JpaUserAchievementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class UserAchievementRepositoryAdapter implements UserAchievementRepository {

    private final JpaUserAchievementRepository jpaUserAchievementRepository;
    private final UserAchievementPersistenceMapper mapper;

    @Override
    public UserAchievement save(UserAchievement userAchievement) {
        UserAchievementEntity entity = mapper.toEntity(userAchievement);
        UserAchievementEntity saved = jpaUserAchievementRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<UserAchievement> findById(Long id) {
        return jpaUserAchievementRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<UserAchievement> findByUserIdAndAchievementId(Long userId, Long achievementId) {
        return jpaUserAchievementRepository.findByUserIdAndAchievementId(userId, achievementId)
                .map(mapper::toDomain);
    }

    @Override
    public List<UserAchievement> findByUserId(Long userId) {
        return jpaUserAchievementRepository.findByUserId(userId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserAchievement> findAll() {
        return jpaUserAchievementRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
