package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class GroupStatisticsResponse {
    private UUID groupPublicId;
    private String groupName;
    private Integer totalMembers;
    private Integer totalSessions;
    private Integer totalMinutes;
    private Double totalHours;
    private Double averageFocus;
    private String mostStudiedSubject;
}
