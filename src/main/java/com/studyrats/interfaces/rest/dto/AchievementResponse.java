package com.studyrats.interfaces.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AchievementResponse {
    private UUID publicId;
    private String name;
    private String description;
    private String criteria;
    private Integer points;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
