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
public class GroupMember {
    private Long id;
    private UUID publicId;
    private Long groupId;
    private Long userId;
    private GroupMemberRole role;
    private GroupMemberStatus status;
    private LocalDateTime joinedAt;
}
