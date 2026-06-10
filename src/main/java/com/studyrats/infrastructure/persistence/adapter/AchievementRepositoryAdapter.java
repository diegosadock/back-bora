package com.studyrats.infrastructure.persistence.adapter;

import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.domain.repository.AchievementRepository;
import com.studyrats.infrastructure.persistence.entity.AchievementEntity;
import com.studyrats.infrastructure.persistence.mapper.AchievementPersistenceMapper;
import com.studyrats.infrastructure.persistence.repository.JpaAchievementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class AchievementRepositoryAdapter implements AchievementRepository {

    private final JpaAchievementRepository jpaAchievementRepository;
    private final AchievementPersistenceMapper mapper;

    @Override
    public Achievement save(Achievement achievement) {
        AchievementEntity entity = mapper.toEntity(achievement);
        AchievementEntity saved = jpaAchievementRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Achievement> findByPublicId(UUID publicId) {
        return jpaAchievementRepository.findByPublicId(publicId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Achievement> findById(Long id) {
        return jpaAchievementRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Achievement> findAll() {
        return jpaAchievementRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Achievement achievement) {
        AchievementEntity entity = mapper.toEntity(achievement);
        jpaAchievementRepository.delete(entity);
    }
}
