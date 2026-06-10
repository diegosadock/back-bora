package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.AchievementService;
import com.studyrats.domain.model.achievement.Achievement;
import com.studyrats.interfaces.rest.dto.AchievementResponse;
import com.studyrats.interfaces.rest.dto.CreateAchievementRequest;
import com.studyrats.interfaces.rest.dto.UpdateAchievementRequest;
import com.studyrats.interfaces.rest.mapper.AchievementRestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/achievements")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;
    private final AchievementRestMapper achievementRestMapper;

    @GetMapping
    public ResponseEntity<List<AchievementResponse>> getAll() {
        List<AchievementResponse> responses = achievementService.findAll().stream()
                .map(achievementRestMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{publicId}")
    public ResponseEntity<AchievementResponse> getByPublicId(@PathVariable UUID publicId) {
        Achievement achievement = achievementService.findByPublicId(publicId);
        return ResponseEntity.ok(achievementRestMapper.toResponse(achievement));
    }

    @PostMapping
    public ResponseEntity<AchievementResponse> create(@Valid @RequestBody CreateAchievementRequest request) {
        Achievement achievement = achievementRestMapper.toModel(request);
        Achievement saved = achievementService.create(achievement);
        return ResponseEntity.status(HttpStatus.CREATED).body(achievementRestMapper.toResponse(saved));
    }

    @PutMapping("/{publicId}")
    public ResponseEntity<AchievementResponse> update(
            @PathVariable UUID publicId,
            @Valid @RequestBody UpdateAchievementRequest request) {
        Achievement updatedFields = Achievement.builder()
                .name(request.getName())
                .description(request.getDescription())
                .criteria(request.getCriteria())
                .points(request.getPoints())
                .build();
        Achievement updated = achievementService.update(publicId, updatedFields);
        return ResponseEntity.ok(achievementRestMapper.toResponse(updated));
    }

    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(@PathVariable UUID publicId) {
        achievementService.delete(publicId);
        return ResponseEntity.noContent().build();
    }
}
