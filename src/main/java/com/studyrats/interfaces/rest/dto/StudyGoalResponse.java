package com.studyrats.interfaces.rest.dto;

import com.studyrats.domain.model.studygoal.StudyGoalStatus;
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
public class StudyGoalResponse {
    private UUID publicId;
    private UUID userPublicId;
    private UUID groupPublicId;
    private UUID subjectPublicId;
    private String title;
    private Integer targetMinutes;
    private LocalDate startDate;
    private LocalDate endDate;
    private StudyGoalStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
