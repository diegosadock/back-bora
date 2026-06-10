package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.service.SubjectService;
import com.studyrats.domain.model.subject.Subject;
import com.studyrats.interfaces.rest.dto.CreateSubjectRequest;
import com.studyrats.interfaces.rest.dto.SubjectResponse;
import com.studyrats.interfaces.rest.dto.UpdateSubjectRequest;
import com.studyrats.interfaces.rest.mapper.SubjectRestMapper;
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
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;
    private final SubjectRestMapper subjectRestMapper;

    @GetMapping
    public ResponseEntity<List<SubjectResponse>> getAll() {
        List<SubjectResponse> responses = subjectService.findAll().stream()
                .map(subjectRestMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{publicId}")
    public ResponseEntity<SubjectResponse> getByPublicId(@PathVariable UUID publicId) {
        Subject subject = subjectService.findByPublicId(publicId);
        return ResponseEntity.ok(subjectRestMapper.toResponse(subject));
    }

    @PostMapping
    public ResponseEntity<SubjectResponse> create(@Valid @RequestBody CreateSubjectRequest request) {
        Subject subject = subjectRestMapper.toModel(request);
        Subject saved = subjectService.create(subject);
        return ResponseEntity.status(HttpStatus.CREATED).body(subjectRestMapper.toResponse(saved));
    }

    @PutMapping("/{publicId}")
    public ResponseEntity<SubjectResponse> update(@PathVariable UUID publicId, @Valid @RequestBody UpdateSubjectRequest request) {
        Subject updatedFields = Subject.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .build();
        Subject updated = subjectService.update(publicId, updatedFields);
        return ResponseEntity.ok(subjectRestMapper.toResponse(updated));
    }

    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(@PathVariable UUID publicId) {
        subjectService.delete(publicId);
        return ResponseEntity.noContent().build();
    }
}
