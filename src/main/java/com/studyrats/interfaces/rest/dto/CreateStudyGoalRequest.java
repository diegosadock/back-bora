package com.studyrats.interfaces.rest.dto;

import com.studyrats.domain.model.studygoal.StudyGoalStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateStudyGoalRequest {

    private UUID subjectPublicId;

    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Target minutes are required")
    @Min(value = 1, message = "Target minutes must be greater than zero")
    private Integer targetMinutes;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotNull(message = "Status is required")
    private StudyGoalStatus status;
}
