package com.studyrats.infrastructure.persistence.adapter;

import com.studyrats.domain.model.studygroup.GroupMessage;
import com.studyrats.domain.repository.GroupMessageRepository;
import com.studyrats.infrastructure.persistence.entity.GroupMessageEntity;
import com.studyrats.infrastructure.persistence.mapper.GroupMessagePersistenceMapper;
import com.studyrats.infrastructure.persistence.repository.JpaGroupMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GroupMessageRepositoryAdapter implements GroupMessageRepository {

    private final JpaGroupMessageRepository jpaRepository;
    private final GroupMessagePersistenceMapper mapper;

    @Override
    public GroupMessage save(GroupMessage message) {
        GroupMessageEntity entity = mapper.toEntity(message);
        GroupMessageEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<GroupMessage> findByPublicId(UUID publicId) {
        return jpaRepository.findByPublicId(publicId).map(mapper::toDomain);
    }

    @Override
    public List<GroupMessage> findByGroupIdOrderByCreatedAtAsc(Long groupId) {
        return jpaRepository.findByGroupIdOrderByCreatedAtAsc(groupId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(GroupMessage message) {
        jpaRepository.deleteById(message.getId());
    }
}
