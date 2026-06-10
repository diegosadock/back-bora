package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class GroupActivityResponse {
    private String type; // e.g. STUDY_SESSION_CREATED, MEMBER_JOINED, ACHIEVEMENT_UNLOCKED
    private UUID userPublicId;
    private String userName;
    private String subjectName;
    private Integer studyMinutes;
    private String message;
    private LocalDateTime createdAt;
}
