package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.StudyGroupService;
import com.studyrats.infrastructure.security.AuthenticatedUserProvider;
import com.studyrats.interfaces.rest.dto.studygroup.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class StudyGroupController {

    private final StudyGroupService studyGroupService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @PostMapping
    public ResponseEntity<StudyGroupResponse> createGroup(@Valid @RequestBody CreateStudyGroupRequest request) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        StudyGroupResponse response = studyGroupService.createGroup(authUserPublicId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<MyStudyGroupResponse>> findMyGroups() {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<MyStudyGroupResponse> responses = studyGroupService.findMyGroups(authUserPublicId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{groupPublicId}")
    public ResponseEntity<StudyGroupResponse> findByPublicId(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        StudyGroupResponse response = studyGroupService.findByPublicId(authUserPublicId, groupPublicId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{groupPublicId}")
    public ResponseEntity<StudyGroupResponse> update(
            @PathVariable UUID groupPublicId,
            @Valid @RequestBody UpdateStudyGroupRequest request) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        StudyGroupResponse response = studyGroupService.update(authUserPublicId, groupPublicId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{groupPublicId}")
    public ResponseEntity<Void> delete(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        studyGroupService.delete(authUserPublicId, groupPublicId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/join")
    public ResponseEntity<StudyGroupResponse> joinGroup(@Valid @RequestBody JoinGroupRequest request) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        StudyGroupResponse response = studyGroupService.joinGroup(authUserPublicId, request.getInviteCode());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{groupPublicId}/members")
    public ResponseEntity<List<GroupMemberResponse>> findMembers(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<GroupMemberResponse> responses = studyGroupService.findMembers(authUserPublicId, groupPublicId);
        return ResponseEntity.ok(responses);
    }

    @DeleteMapping("/{groupPublicId}/members/{userPublicId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable UUID groupPublicId,
            @PathVariable UUID userPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        studyGroupService.removeMember(authUserPublicId, groupPublicId, userPublicId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{groupPublicId}/leave")
    public ResponseEntity<Void> leaveGroup(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        studyGroupService.leaveGroup(authUserPublicId, groupPublicId);
        return ResponseEntity.noContent().build();
    }
}
