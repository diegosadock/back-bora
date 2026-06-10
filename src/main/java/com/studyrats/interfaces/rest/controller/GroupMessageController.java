package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.GroupMessageService;
import com.studyrats.infrastructure.security.AuthenticatedUserProvider;
import com.studyrats.interfaces.rest.dto.studygroup.CreateGroupMessageRequest;
import com.studyrats.interfaces.rest.dto.studygroup.GroupMessageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups/{groupPublicId}/messages")
@RequiredArgsConstructor
public class GroupMessageController {

    private final GroupMessageService groupMessageService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @GetMapping
    public ResponseEntity<List<GroupMessageResponse>> getMessages(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<GroupMessageResponse> responses = groupMessageService.findMessages(authUserPublicId, groupPublicId);
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<GroupMessageResponse> sendMessage(
            @PathVariable UUID groupPublicId,
            @Valid @RequestBody CreateGroupMessageRequest request) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        GroupMessageResponse response = groupMessageService.sendMessage(authUserPublicId, groupPublicId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{messagePublicId}")
    public ResponseEntity<Void> deleteMessage(
            @PathVariable UUID groupPublicId,
            @PathVariable UUID messagePublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        groupMessageService.deleteMessage(authUserPublicId, groupPublicId, messagePublicId);
        return ResponseEntity.noContent().build();
    }
}
