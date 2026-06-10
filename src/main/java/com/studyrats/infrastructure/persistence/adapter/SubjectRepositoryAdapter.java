package com.studyrats.infrastructure.persistence.adapter;

import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.repository.SubjectRepository;
import com.studyrats.infrastructure.persistence.entity.SubjectEntity;
import com.studyrats.infrastructure.persistence.mapper.SubjectPersistenceMapper;
import com.studyrats.infrastructure.persistence.repository.JpaSubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class SubjectRepositoryAdapter implements SubjectRepository {

    private final JpaSubjectRepository jpaSubjectRepository;
    private final SubjectPersistenceMapper mapper;

    @Override
    public Subject save(Subject subject) {
        SubjectEntity entity = mapper.toEntity(subject);
        SubjectEntity saved = jpaSubjectRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Subject> findByPublicId(UUID publicId) {
        return jpaSubjectRepository.findByPublicId(publicId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Subject> findById(Long id) {
        return jpaSubjectRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Subject> findAll() {
        return jpaSubjectRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Subject subject) {
        SubjectEntity entity = mapper.toEntity(subject);
        jpaSubjectRepository.delete(entity);
    }
}
