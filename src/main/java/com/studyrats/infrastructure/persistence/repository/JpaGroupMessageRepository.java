package com.studyrats.infrastructure.persistence.repository;

import com.studyrats.infrastructure.persistence.entity.GroupMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaGroupMessageRepository extends JpaRepository<GroupMessageEntity, Long> {
    Optional<GroupMessageEntity> findByPublicId(UUID publicId);
    List<GroupMessageEntity> findByGroupIdOrderByCreatedAtAsc(Long groupId);
}
