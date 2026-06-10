package com.studyrats.interfaces.rest.mapper;

import com.studyrats.domain.model.subject.Subject;
import com.studyrats.interfaces.rest.dto.CreateSubjectRequest;
import com.studyrats.interfaces.rest.dto.SubjectResponse;
import org.springframework.stereotype.Component;

@Component
public class SubjectRestMapper {

    public Subject toModel(CreateSubjectRequest request) {
        if (request == null) return null;
        return Subject.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .build();
    }

    public SubjectResponse toResponse(Subject model) {
        if (model == null) return null;
        return SubjectResponse.builder()
                .publicId(model.getPublicId())
                .name(model.getName())
                .description(model.getDescription())
                .category(model.getCategory())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }
}
