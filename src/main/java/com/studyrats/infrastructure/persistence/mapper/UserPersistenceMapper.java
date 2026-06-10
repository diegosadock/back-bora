package com.studyrats.infrastructure.persistence.mapper;

import com.studyrats.domain.model.user.User;
import com.studyrats.infrastructure.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {

    public UserEntity toEntity(User domain) {
        if (domain == null) return null;
        return UserEntity.builder()
                .id(domain.getId())
                .publicId(domain.getPublicId())
                .name(domain.getName())
                .email(domain.getEmail())
                .password(domain.getPassword())
                .country(domain.getCountry())
                .city(domain.getCity())
                .course(domain.getCourse())
                .institution(domain.getInstitution())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    public User toDomain(UserEntity entity) {
        if (entity == null) return null;
        return User.builder()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .name(entity.getName())
                .email(entity.getEmail())
                .password(entity.getPassword())
                .country(entity.getCountry())
                .city(entity.getCity())
                .course(entity.getCourse())
                .institution(entity.getInstitution())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
