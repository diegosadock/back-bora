package com.studyrats.domain.model.achievement;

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
public class UserAchievement {
    private Long id;
    private UUID publicId;
    private Long userId;
    private Long achievementId;
    private LocalDateTime unlockedAt;
}
