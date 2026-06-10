package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.AchievementService;
import com.studyrats.application.service.UserAchievementService;
import com.studyrats.application.service.UserService;
import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.domain.model.achievement.UserAchievement;
import com.studyrats.domain.model.user.User;
import com.studyrats.interfaces.rest.dto.UserAchievementResponse;
import com.studyrats.interfaces.rest.mapper.UserAchievementRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users/{userPublicId}/achievements")
@RequiredArgsConstructor
public class UserAchievementController {

    private final UserAchievementService userAchievementService;
    private final UserService userService;
    private final AchievementService achievementService;
    private final UserAchievementRestMapper mapper;

    @PostMapping("/{achievementPublicId}")
    public ResponseEntity<UserAchievementResponse> unlock(
            @PathVariable UUID userPublicId,
            @PathVariable UUID achievementPublicId) {
        UserAchievement unlocked = userAchievementService.unlockAchievement(userPublicId, achievementPublicId);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(unlocked));
    }

    @GetMapping
    public ResponseEntity<List<UserAchievementResponse>> getByUser(@PathVariable UUID userPublicId) {
        List<UserAchievementResponse> responses = userAchievementService.findByUser(userPublicId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    private UserAchievementResponse mapToResponse(UserAchievement model) {
        UUID userPublicId = null;
        if (model.getUserId() != null) {
            try {
                User user = userService.findById(model.getUserId());
                userPublicId = user.getPublicId();
            } catch (Exception ignored) {}
        }

        UUID achievementPublicId = null;
        if (model.getAchievementId() != null) {
            try {
                Achievement achievement = achievementService.findById(model.getAchievementId());
                achievementPublicId = achievement.getPublicId();
            } catch (Exception ignored) {}
        }

        return mapper.toResponse(model, userPublicId, achievementPublicId);
    }
}
