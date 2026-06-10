package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class StudyGroupResponse {
    private UUID publicId;
    private UUID ownerUserPublicId;
    private String name;
    private String description;
    private String visibility;
    private String inviteCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
