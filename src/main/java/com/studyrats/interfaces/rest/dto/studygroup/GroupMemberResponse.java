package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class GroupMemberResponse {
    private UUID publicId;
    private UUID userPublicId;
    private String userName;
    private String userEmail;
    private String course;
    private String institution;
    private String role;
    private String status;
    private LocalDateTime joinedAt;
}
