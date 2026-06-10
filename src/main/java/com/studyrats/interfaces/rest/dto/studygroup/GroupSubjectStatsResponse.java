package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupSubjectStatsResponse {
    private UUID subjectPublicId;
    private String subjectName;
    private String category;
    private Integer totalMinutes;
    private Double totalHours;
    private Integer totalSessions;
    private Double averageFocus;
}
