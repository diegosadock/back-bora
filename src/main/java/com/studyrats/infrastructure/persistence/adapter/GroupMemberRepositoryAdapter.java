package com.studyrats.infrastructure.persistence.adapter;

import com.studyrats.domain.model.studygroup.GroupMember;
import com.studyrats.domain.repository.GroupMemberRepository;
import com.studyrats.infrastructure.persistence.entity.GroupMemberEntity;
import com.studyrats.infrastructure.persistence.mapper.GroupMemberPersistenceMapper;
import com.studyrats.infrastructure.persistence.repository.JpaGroupMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GroupMemberRepositoryAdapter implements GroupMemberRepository {

    private final JpaGroupMemberRepository repository;
    private final GroupMemberPersistenceMapper mapper;

    @Override
    public GroupMember save(GroupMember member) {
        if (member.getPublicId() == null) {
            member.setPublicId(UUID.randomUUID());
        }
        GroupMemberEntity entity = mapper.toEntity(member);
        GroupMemberEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<GroupMember> findByPublicId(UUID publicId) {
        return repository.findByPublicId(publicId).map(mapper::toDomain);
    }

    @Override
    public Optional<GroupMember> findByGroupIdAndUserId(Long groupId, Long userId) {
        return repository.findByGroupIdAndUserId(groupId, userId).map(mapper::toDomain);
    }

    @Override
    public List<GroupMember> findByGroupId(Long groupId) {
        return repository.findByGroupId(groupId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<GroupMember> findByUserId(Long userId) {
        return repository.findByUserId(userId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public boolean existsByGroupIdAndUserId(Long groupId, Long userId) {
        return repository.existsByGroupIdAndUserId(groupId, userId);
    }

    @Override
    public void delete(GroupMember member) {
        repository.delete(mapper.toEntity(member));
    }
}
