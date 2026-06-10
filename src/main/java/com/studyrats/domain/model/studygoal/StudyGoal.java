package com.studyrats.domain.model.studygoal;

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
public class StudyGoal {
    private Long id;
    private UUID publicId;
    private Long userId;
    private Long groupId;
    private Long subjectId;
    private String title;
    private Integer targetMinutes;
    private LocalDate startDate;
    private LocalDate endDate;
    private StudyGoalStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
