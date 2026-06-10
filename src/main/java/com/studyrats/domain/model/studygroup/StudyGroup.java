package com.studyrats.domain.model.studygroup;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyGroup {
    private Long id;
    private UUID publicId;
    private Long ownerUserId;
    private String name;
    private String description;
    private GroupVisibility visibility;
    private String inviteCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
