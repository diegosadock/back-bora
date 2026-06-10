package com.studyrats.interfaces.rest.dto;

import com.studyrats.domain.model.studysession.Difficulty;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudySessionResponse {
    private UUID publicId;
    private UUID userPublicId;
    private String userName;
    private UUID groupPublicId;
    private UUID subjectPublicId;
    private String topic;
    private Integer studyMinutes;
    private Integer focusLevel;
    private Difficulty difficulty;
    private StudySessionStatus status;
    private LocalDate studyDate;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
