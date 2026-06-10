package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class GroupRankingItemResponse {
    private Integer position;
    private UUID userPublicId;
    private String userName;
    private String country;
    private String course;
    private Integer totalMinutes;
    private Double totalHours;
    private Integer streakDays;
}
