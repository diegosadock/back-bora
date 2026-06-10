package com.studyrats.infrastructure.persistence.adapter;

import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.infrastructure.persistence.entity.StudyGroupEntity;
import com.studyrats.infrastructure.persistence.mapper.StudyGroupPersistenceMapper;
import com.studyrats.infrastructure.persistence.repository.JpaStudyGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class StudyGroupRepositoryAdapter implements StudyGroupRepository {

    private final JpaStudyGroupRepository repository;
    private final StudyGroupPersistenceMapper mapper;

    @Override
    public StudyGroup save(StudyGroup group) {
        if (group.getPublicId() == null) {
            group.setPublicId(UUID.randomUUID());
        }
        StudyGroupEntity entity = mapper.toEntity(group);
        StudyGroupEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<StudyGroup> findByPublicId(UUID publicId) {
        return repository.findByPublicId(publicId).map(mapper::toDomain);
    }

    @Override
    public Optional<StudyGroup> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<StudyGroup> findByInviteCode(String inviteCode) {
        return repository.findByInviteCode(inviteCode).map(mapper::toDomain);
    }

    @Override
    public List<StudyGroup> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void delete(StudyGroup group) {
        repository.delete(mapper.toEntity(group));
    }

    @Override
    public boolean existsByInviteCode(String inviteCode) {
        return repository.existsByInviteCode(inviteCode);
    }
}
