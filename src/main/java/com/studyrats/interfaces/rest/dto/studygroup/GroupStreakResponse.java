package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class GroupStreakResponse {
    private UUID userPublicId;
    private String userName;
    private Integer streakDays;
    private LocalDate lastStudyDate;
}
