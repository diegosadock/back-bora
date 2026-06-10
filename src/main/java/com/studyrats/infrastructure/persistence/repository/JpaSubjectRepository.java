package com.studyrats.infrastructure.persistence.repository;

import com.studyrats.infrastructure.persistence.entity.SubjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface JpaSubjectRepository extends JpaRepository<SubjectEntity, Long> {
    Optional<SubjectEntity> findByPublicId(UUID publicId);
}
