package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.GroupActivityService;
import com.studyrats.infrastructure.security.AuthenticatedUserProvider;
import com.studyrats.interfaces.rest.dto.studygroup.GroupActivityResponse;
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
public class GroupFeedController {

    private final GroupActivityService groupActivityService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @GetMapping("/feed")
    public ResponseEntity<List<GroupActivityResponse>> getGroupFeed(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<GroupActivityResponse> feed = groupActivityService.getGroupFeed(authUserPublicId, groupPublicId);
        return ResponseEntity.ok(feed);
    }
}
