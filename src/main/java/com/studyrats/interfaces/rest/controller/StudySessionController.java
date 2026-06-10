package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.StudySessionService;
import com.studyrats.application.service.SubjectService;
import com.studyrats.application.service.UserService;
import com.studyrats.domain.model.studygroup.StudyGroup;
import com.studyrats.domain.model.studysession.StudySession;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.domain.model.user.User;
import com.studyrats.domain.repository.StudyGroupRepository;
import com.studyrats.infrastructure.security.AuthenticatedUserProvider;
import com.studyrats.interfaces.rest.dto.CreateStudySessionRequest;
import com.studyrats.interfaces.rest.dto.StudySessionResponse;
import com.studyrats.interfaces.rest.dto.UpdateStudySessionRequest;
import com.studyrats.interfaces.rest.mapper.StudySessionRestMapper;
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
public class StudySessionController {

    private final StudySessionService studySessionService;
    private final UserService userService;
    private final SubjectService subjectService;
    private final StudyGroupRepository studyGroupRepository;
    private final StudySessionRestMapper studySessionRestMapper;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @PostMapping("/api/groups/{groupPublicId}/study-sessions")
    public ResponseEntity<StudySessionResponse> createInGroup(
            @PathVariable UUID groupPublicId,
            @Valid @RequestBody CreateStudySessionRequest request) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        StudySession session = studySessionRestMapper.toModel(request);
        StudySession saved = studySessionService.createInGroup(authUserPublicId, groupPublicId, request.getSubjectPublicId(), session);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(saved));
    }

    @GetMapping("/api/groups/{groupPublicId}/study-sessions")
    public ResponseEntity<List<StudySessionResponse>> getGroupSessions(@PathVariable UUID groupPublicId) {
        List<StudySessionResponse> responses = studySessionService.findByGroup(groupPublicId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/api/groups/{groupPublicId}/study-sessions/me")
    public ResponseEntity<List<StudySessionResponse>> getMyGroupSessions(@PathVariable UUID groupPublicId) {
        UUID authUserPublicId = authenticatedUserProvider.getAuthenticatedUserPublicId();
        List<StudySessionResponse> responses = studySessionService.findMineInGroup(authUserPublicId, groupPublicId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/api/study-sessions/{publicId}")
    public ResponseEntity<StudySessionResponse> update(
            @PathVariable UUID publicId,
            @Valid @RequestBody UpdateStudySessionRequest request) {
        StudySession updatedFields = studySessionRestMapper.toModel(request);
        StudySession updated = studySessionService.update(publicId, request.getSubjectPublicId(), updatedFields);
        return ResponseEntity.ok(mapToResponse(updated));
    }

    @DeleteMapping("/api/study-sessions/{publicId}")
    public ResponseEntity<Void> delete(@PathVariable UUID publicId) {
        studySessionService.delete(publicId);
        return ResponseEntity.noContent().build();
    }

    private StudySessionResponse mapToResponse(StudySession session) {
        UUID userPublicId = null;
        String userName = null;
        if (session.getUserId() != null) {
            try {
                User user = userService.findById(session.getUserId());
                userPublicId = user.getPublicId();
                userName = user.getName();
            } catch (Exception ignored) {}
        }

        UUID subjectPublicId = null;
        if (session.getSubjectId() != null) {
            try {
                Subject subject = subjectService.findById(session.getSubjectId());
                subjectPublicId = subject.getPublicId();
            } catch (Exception ignored) {}
        }

        UUID groupPublicId = null;
        if (session.getGroupId() != null) {
            try {
                groupPublicId = studyGroupRepository.findById(session.getGroupId())
                        .map(StudyGroup::getPublicId)
                        .orElse(null);
            } catch (Exception ignored) {}
        }

        return studySessionRestMapper.toResponse(session, userPublicId, userName, subjectPublicId, groupPublicId);
    }
}
