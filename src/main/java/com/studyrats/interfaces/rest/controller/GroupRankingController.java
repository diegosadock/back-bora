package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.GroupRankingService;
import com.studyrats.application.service.GroupStreakService;
import com.studyrats.infrastructure.security.AuthenticatedUserProvider;
import com.studyrats.interfaces.rest.dto.studygroup.GroupRankingItemResponse;
import com.studyrats.interfaces.rest.dto.studygroup.GroupStreakResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups/{groupPublicId}")
@RequiredArgsConstructor
public class GroupRankingController {

    private final GroupRankingService groupRankingService;
    private final GroupStreakService groupStreakService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @GetMapping("/ranking")
    public ResponseEntity<List<GroupRankingItemResponse>> getGroupRanking(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<GroupRankingItemResponse> response = groupRankingService.getGroupRanking(authUserPublicId, groupPublicId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/streaks")
    public ResponseEntity<List<GroupStreakResponse>> getGroupStreaks(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<GroupStreakResponse> response = groupStreakService.getGroupStreaks(authUserPublicId, groupPublicId);
        return ResponseEntity.ok(response);
    }
}
