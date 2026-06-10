package com.studyrats.domain.model.studysession;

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
public class StudySession {
    private Long id;
    private UUID publicId;
    private Long userId;
    private Long groupId;
    private Long subjectId;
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
