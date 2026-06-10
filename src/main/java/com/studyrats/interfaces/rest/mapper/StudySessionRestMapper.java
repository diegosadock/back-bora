package com.studyrats.interfaces.rest.mapper;

import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.interfaces.rest.dto.CreateStudySessionRequest;
import com.studyrats.interfaces.rest.dto.StudySessionResponse;
import com.studyrats.interfaces.rest.dto.UpdateStudySessionRequest;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class StudySessionRestMapper {

    public StudySession toModel(CreateStudySessionRequest request) {
        if (request == null) return null;
        return StudySession.builder()
                .topic(request.getTopic())
                .studyMinutes(request.getStudyMinutes())
                .focusLevel(request.getFocusLevel())
                .difficulty(request.getDifficulty())
                .status(request.getStatus())
                .studyDate(request.getStudyDate())
                .notes(request.getNotes())
                .build();
    }

    public StudySession toModel(UpdateStudySessionRequest request) {
        if (request == null) return null;
        return StudySession.builder()
                .topic(request.getTopic())
                .studyMinutes(request.getStudyMinutes())
                .focusLevel(request.getFocusLevel())
                .difficulty(request.getDifficulty())
                .status(request.getStatus())
                .studyDate(request.getStudyDate())
                .notes(request.getNotes())
                .build();
    }

    public StudySessionResponse toResponse(StudySession model, UUID userPublicId, String userName, UUID subjectPublicId, UUID groupPublicId) {
        if (model == null) return null;
        return StudySessionResponse.builder()
                .publicId(model.getPublicId())
                .userPublicId(userPublicId)
                .userName(userName)
                .groupPublicId(groupPublicId)
                .subjectPublicId(subjectPublicId)
                .topic(model.getTopic())
                .studyMinutes(model.getStudyMinutes())
                .focusLevel(model.getFocusLevel())
                .difficulty(model.getDifficulty())
                .status(model.getStatus())
                .studyDate(model.getStudyDate())
                .notes(model.getNotes())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }
}
