package com.studyrats.infrastructure.persistence.adapter;

import com.studyrats.domain.model.studygoal.StudyGoal;
import com.studyrats.domain.repository.StudyGoalRepository;
import com.studyrats.infrastructure.persistence.entity.StudyGoalEntity;
import com.studyrats.infrastructure.persistence.mapper.StudyGoalPersistenceMapper;
import com.studyrats.infrastructure.persistence.repository.JpaStudyGoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class StudyGoalRepositoryAdapter implements StudyGoalRepository {

    private final JpaStudyGoalRepository jpaStudyGoalRepository;
    private final StudyGoalPersistenceMapper mapper;

    @Override
    public StudyGoal save(StudyGoal studyGoal) {
        StudyGoalEntity entity = mapper.toEntity(studyGoal);
        StudyGoalEntity saved = jpaStudyGoalRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<StudyGoal> findByPublicId(UUID publicId) {
        return jpaStudyGoalRepository.findByPublicId(publicId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<StudyGoal> findById(Long id) {
        return jpaStudyGoalRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<StudyGoal> findAll() {
        return jpaStudyGoalRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudyGoal> findByUserId(Long userId) {
        return jpaStudyGoalRepository.findByUserId(userId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudyGoal> findByGroupId(Long groupId) {
        return jpaStudyGoalRepository.findByGroupId(groupId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<StudyGoal> findByUserIdAndGroupId(Long userId, Long groupId) {
        return jpaStudyGoalRepository.findByUserIdAndGroupId(userId, groupId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void delete(StudyGoal studyGoal) {
        StudyGoalEntity entity = mapper.toEntity(studyGoal);
        jpaStudyGoalRepository.delete(entity);
    }
}
