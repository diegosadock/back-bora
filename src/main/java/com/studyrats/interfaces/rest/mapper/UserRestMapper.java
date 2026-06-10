package com.studyrats.interfaces.rest.mapper;

import com.studyrats.domain.model.user.User;
import com.studyrats.interfaces.rest.dto.CreateUserRequest;
import com.studyrats.interfaces.rest.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserRestMapper {

    public User toModel(CreateUserRequest request) {
        if (request == null) return null;
        return User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .country(request.getCountry())
                .city(request.getCity())
                .course(request.getCourse())
                .institution(request.getInstitution())
                .build();
    }

    public UserResponse toResponse(User model) {
        if (model == null) return null;
        return UserResponse.builder()
                .publicId(model.getPublicId())
                .name(model.getName())
                .email(model.getEmail())
                .country(model.getCountry())
                .city(model.getCity())
                .course(model.getCourse())
                .institution(model.getInstitution())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }
}
