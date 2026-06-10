package com.studyrats.interfaces.rest.dto;

import com.studyrats.domain.model.studysession.Difficulty;
import com.studyrats.domain.model.studysession.StudySessionStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class CreateStudySessionRequest {

    @NotNull(message = "Subject public ID is required")
    private UUID subjectPublicId;

    private String topic;

    @NotNull(message = "Study minutes are required")
    @Min(value = 1, message = "Study minutes must be at least 1")
    private Integer studyMinutes;

    @Min(value = 1, message = "Focus level must be at least 1")
    @Max(value = 10, message = "Focus level cannot be more than 10")
    private Integer focusLevel;

    @NotNull(message = "Difficulty is required")
    private Difficulty difficulty;

    @NotNull(message = "Status is required")
    private StudySessionStatus status;

    @NotNull(message = "Study date is required")
    private LocalDate studyDate;

    private String notes;
}
