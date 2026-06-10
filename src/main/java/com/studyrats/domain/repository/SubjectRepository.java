package com.studyrats.domain.repository;

import com.studyrats.domain.model.subject.Subject;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubjectRepository {
    Subject save(Subject subject);
    Optional<Subject> findByPublicId(UUID publicId);
    Optional<Subject> findById(Long id);
    List<Subject> findAll();
    void delete(Subject subject);
}
