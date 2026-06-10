package com.studyrats.interfaces.rest.mapper;

import com.studyrats.domain.model.studygoal.StudyGoal;
import com.studyrats.interfaces.rest.dto.CreateStudyGoalRequest;
import com.studyrats.interfaces.rest.dto.StudyGoalResponse;
import com.studyrats.interfaces.rest.dto.UpdateStudyGoalRequest;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class StudyGoalRestMapper {

    public StudyGoal toModel(CreateStudyGoalRequest request) {
        if (request == null) return null;
        return StudyGoal.builder()
                .title(request.getTitle())
                .targetMinutes(request.getTargetMinutes())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(request.getStatus())
                .build();
    }

    public StudyGoal toModel(UpdateStudyGoalRequest request) {
        if (request == null) return null;
        return StudyGoal.builder()
                .title(request.getTitle())
                .targetMinutes(request.getTargetMinutes())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(request.getStatus())
                .build();
    }

    public StudyGoalResponse toResponse(StudyGoal model, UUID userPublicId, UUID subjectPublicId, UUID groupPublicId) {
        if (model == null) return null;
        return StudyGoalResponse.builder()
                .publicId(model.getPublicId())
                .userPublicId(userPublicId)
                .subjectPublicId(subjectPublicId)
                .groupPublicId(groupPublicId)
                .title(model.getTitle())
                .targetMinutes(model.getTargetMinutes())
                .startDate(model.getStartDate())
                .endDate(model.getEndDate())
                .status(model.getStatus())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }
}
