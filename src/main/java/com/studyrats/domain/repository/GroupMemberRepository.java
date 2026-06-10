package com.studyrats.domain.repository;

import com.studyrats.domain.model.studygroup.GroupMember;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GroupMemberRepository {
    GroupMember save(GroupMember member);
    Optional<GroupMember> findByPublicId(UUID publicId);
    Optional<GroupMember> findByGroupIdAndUserId(Long groupId, Long userId);
    List<GroupMember> findByGroupId(Long groupId);
    List<GroupMember> findByUserId(Long userId);
    boolean existsByGroupIdAndUserId(Long groupId, Long userId);
    void delete(GroupMember member);
}
