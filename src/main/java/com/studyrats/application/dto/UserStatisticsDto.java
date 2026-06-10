package com.studyrats.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStatisticsDto {
    private UUID userPublicId;
    private String userName;
    private Long totalSessions;
    private Long totalMinutes;
    private Double totalHours;
    private Double averageFocus;
    private String mostStudiedSubject;
}
