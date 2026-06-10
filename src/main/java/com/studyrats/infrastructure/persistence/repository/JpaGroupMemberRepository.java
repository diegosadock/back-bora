package com.studyrats.infrastructure.persistence.repository;

import com.studyrats.infrastructure.persistence.entity.GroupMemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaGroupMemberRepository extends JpaRepository<GroupMemberEntity, Long> {
    Optional<GroupMemberEntity> findByPublicId(UUID publicId);
    Optional<GroupMemberEntity> findByGroupIdAndUserId(Long groupId, Long userId);
    List<GroupMemberEntity> findByGroupId(Long groupId);
    List<GroupMemberEntity> findByUserId(Long userId);
    boolean existsByGroupIdAndUserId(Long groupId, Long userId);
}
