package com.studyrats.domain.repository;

import com.studyrats.domain.model.studygroup.GroupMessage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GroupMessageRepository {
    GroupMessage save(GroupMessage message);
    Optional<GroupMessage> findByPublicId(UUID publicId);
    List<GroupMessage> findByGroupIdOrderByCreatedAtAsc(Long groupId);
    void delete(GroupMessage message);
}
