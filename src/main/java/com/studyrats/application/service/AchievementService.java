package com.studyrats.application.service;

import com.studyrats.domain.exception.ResourceNotFoundException;
import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.domain.repository.AchievementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AchievementService {

    private final AchievementRepository achievementRepository;

    @Transactional
    public Achievement create(Achievement achievement) {
        if (achievement.getPublicId() == null) {
            achievement.setPublicId(UUID.randomUUID());
        }
        achievement.setCreatedAt(LocalDateTime.now());
        achievement.setUpdatedAt(LocalDateTime.now());
        return achievementRepository.save(achievement);
    }

    public Achievement findByPublicId(UUID publicId) {
        return achievementRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Achievement not found"));
    }

    public Achievement findById(Long id) {
        return achievementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Achievement not found"));
    }

    public List<Achievement> findAll() {
        return achievementRepository.findAll();
    }

    @Transactional
    public Achievement update(UUID publicId, Achievement updatedFields) {
        Achievement achievement = findByPublicId(publicId);
        achievement.setName(updatedFields.getName());
        achievement.setDescription(updatedFields.getDescription());
        achievement.setCriteria(updatedFields.getCriteria());
        achievement.setPoints(updatedFields.getPoints());
        achievement.setUpdatedAt(LocalDateTime.now());
        return achievementRepository.save(achievement);
    }

    @Transactional
    public void delete(UUID publicId) {
        Achievement achievement = findByPublicId(publicId);
        achievementRepository.delete(achievement);
    }
}
