package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class MyStudyGroupResponse {
    private UUID publicId;
    private String name;
    private String description;
    private String visibility;
    private String inviteCode;
    private String role;
    private String status;
    private Integer membersCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
