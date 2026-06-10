package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.GroupDashboardService;
import com.studyrats.application.service.GroupStatisticsService;
import com.studyrats.infrastructure.security.AuthenticatedUserProvider;
import com.studyrats.interfaces.rest.dto.studygroup.GroupDashboardResponse;
import com.studyrats.interfaces.rest.dto.studygroup.GroupStatisticsResponse;
import com.studyrats.interfaces.rest.dto.studygroup.GroupSubjectStatsResponse;
import com.studyrats.application.service.GroupSubjectStatsService;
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
public class GroupDashboardController {

    private final GroupDashboardService groupDashboardService;
    private final GroupStatisticsService groupStatisticsService;
    private final GroupSubjectStatsService groupSubjectStatsService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @GetMapping("/dashboard")
    public ResponseEntity<GroupDashboardResponse> getDashboard(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        GroupDashboardResponse response = groupDashboardService.getDashboard(authUserPublicId, groupPublicId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    public ResponseEntity<GroupStatisticsResponse> getStatistics(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        GroupStatisticsResponse response = groupStatisticsService.getGroupStatistics(authUserPublicId, groupPublicId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/subjects/ranking")
    public ResponseEntity<List<GroupSubjectStatsResponse>> getSubjectRanking(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<GroupSubjectStatsResponse> responses = groupSubjectStatsService.getMostStudiedSubjects(authUserPublicId, groupPublicId);
        return ResponseEntity.ok(responses);
    }
}
