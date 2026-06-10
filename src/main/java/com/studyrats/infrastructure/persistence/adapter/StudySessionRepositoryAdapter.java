package com.studyrats.infrastructure.persistence.adapter;

import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.repository.StudySessionRepository;
import com.studyrats.infrastructure.persistence.entity.StudySessionEntity;
import com.studyrats.infrastructure.persistence.mapper.StudySessionPersistenceMapper;
import com.studyrats.infrastructure.persistence.repository.JpaStudySessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class StudySessionRepositoryAdapter implements StudySessionRepository {

    private final JpaStudySessionRepository jpaStudySessionRepository;
    private final StudySessionPersistenceMapper mapper;

    @Override
    public StudySession save(StudySession studySession) {
        StudySessionEntity entity = mapper.toEntity(studySession);
        StudySessionEntity saved = jpaStudySessionRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<StudySession> findByPublicId(UUID publicId) {
        return jpaStudySessionRepository.findByPublicId(publicId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<StudySession> findById(Long id) {
        return jpaStudySessionRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<StudySession> findAll() {
        return jpaStudySessionRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudySession> findByUserId(Long userId) {
        return jpaStudySessionRepository.findByUserId(userId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudySession> findBySubjectId(Long subjectId) {
        return jpaStudySessionRepository.findBySubjectId(subjectId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudySession> findByGroupId(Long groupId) {
        return jpaStudySessionRepository.findByGroupId(groupId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<StudySession> findByGroupIdAndUserId(Long groupId, Long userId) {
        return jpaStudySessionRepository.findByGroupIdAndUserId(groupId, userId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void delete(StudySession studySession) {
        StudySessionEntity entity = mapper.toEntity(studySession);
        jpaStudySessionRepository.delete(entity);
    }
}
