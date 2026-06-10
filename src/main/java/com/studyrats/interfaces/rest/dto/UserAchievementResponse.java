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
public class UserAchievementResponse {
    private UUID publicId;
    private UUID userPublicId;
    private UUID achievementPublicId;
    private LocalDateTime unlockedAt;
}
