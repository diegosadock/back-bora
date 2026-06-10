package com.studyrats.infrastructure.persistence.repository;

import com.studyrats.infrastructure.persistence.entity.StudyGroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaStudyGroupRepository extends JpaRepository<StudyGroupEntity, Long> {
    Optional<StudyGroupEntity> findByPublicId(UUID publicId);
    Optional<StudyGroupEntity> findByInviteCode(String inviteCode);
    boolean existsByInviteCode(String inviteCode);
}
