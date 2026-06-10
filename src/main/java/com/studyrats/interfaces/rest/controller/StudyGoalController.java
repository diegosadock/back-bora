package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.StudyGoalService;
import com.studyrats.application.service.SubjectService;
import com.studyrats.application.service.UserService;
import com.studyrats.domain.model.studygoal.StudyGoal;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.infrastructure.security.AuthenticatedUserProvider;
import com.studyrats.interfaces.rest.dto.CreateStudyGoalRequest;
import com.studyrats.interfaces.rest.dto.StudyGoalResponse;
import com.studyrats.interfaces.rest.dto.UpdateStudyGoalRequest;
import com.studyrats.interfaces.rest.mapper.StudyGoalRestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class StudyGoalController {

    private final StudyGoalService studyGoalService;
    private final UserService userService;
    private final SubjectService subjectService;
    private final StudyGroupRepository studyGroupRepository;
    private final StudyGoalRestMapper studyGoalRestMapper;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @GetMapping("/api/study-goals/me")
    public ResponseEntity<List<StudyGoalResponse>> getMyPersonalGoals() {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<StudyGoalResponse> responses = studyGoalService.findPersonalGoals(authUserPublicId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/api/groups/{groupPublicId}/study-goals")
    public ResponseEntity<List<StudyGoalResponse>> getGroupGoals(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<StudyGoalResponse> responses = studyGoalService.findGroupGoals(authUserPublicId, groupPublicId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/api/study-goals")
    public ResponseEntity<StudyGoalResponse> createPersonalGoal(@Valid @RequestBody CreateStudyGoalRequest request) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        StudyGoal goal = studyGoalRestMapper.toModel(request);
        StudyGoal saved = studyGoalService.create(authUserPublicId, request.getSubjectPublicId(), goal);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(saved));
    }

    @PostMapping("/api/groups/{groupPublicId}/study-goals")
    public ResponseEntity<StudyGoalResponse> createGroupGoal(
            @PathVariable UUID groupPublicId,
            @Valid @RequestBody CreateStudyGoalRequest request) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        StudyGoal goal = studyGoalRestMapper.toModel(request);
        StudyGoal saved = studyGoalService.createInGroup(authUserPublicId, groupPublicId, request.getSubjectPublicId(), goal);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(saved));
    }

    @PutMapping("/api/study-goals/{publicId}")
    public ResponseEntity<StudyGoalResponse> update(
            @PathVariable UUID publicId,
            @Valid @RequestBody UpdateStudyGoalRequest request) {
        StudyGoal updatedFields = studyGoalRestMapper.toModel(request);
        StudyGoal updated = studyGoalService.update(publicId, request.getSubjectPublicId(), updatedFields);
        return ResponseEntity.ok(mapToResponse(updated));
    }

    @DeleteMapping("/api/study-goals/{publicId}")
    public ResponseEntity<Void> delete(@PathVariable UUID publicId) {
        studyGoalService.delete(publicId);
        return ResponseEntity.noContent().build();
    }

    private StudyGoalResponse mapToResponse(StudyGoal goal) {
        UUID userPublicId = null;
        if (goal.getUserId() != null) {
            try {
                User user = userService.findById(goal.getUserId());
                userPublicId = user.getPublicId();
            } catch (Exception ignored) {}
        }

        UUID subjectPublicId = null;
        if (goal.getSubjectId() != null) {
            try {
                Subject subject = subjectService.findById(goal.getSubjectId());
                subjectPublicId = subject.getPublicId();
            } catch (Exception ignored) {}
        }

        UUID groupPublicId = null;
        if (goal.getGroupId() != null) {
            try {
                groupPublicId = studyGroupRepository.findById(goal.getGroupId())
                        .map(StudyGroup::getPublicId)
                        .orElse(null);
            } catch (Exception ignored) {}
        }

        return studyGoalRestMapper.toResponse(goal, userPublicId, subjectPublicId, groupPublicId);
    }
}
