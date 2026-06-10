package com.studyrats.interfaces.rest.controller;

import com.studyrats.application.dto.UserStatisticsDto;
import com.studyrats.application.service.UserService;
import com.studyrats.application.service.UserStatisticsService;
import com.studyrats.domain.model.user.User;
import com.studyrats.interfaces.rest.dto.CreateUserRequest;
import com.studyrats.interfaces.rest.dto.UpdateUserRequest;
import com.studyrats.interfaces.rest.dto.UserResponse;
import com.studyrats.interfaces.rest.mapper.UserRestMapper;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserRestMapper userRestMapper;
    private final UserStatisticsService userStatisticsService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll() {
        List<UserResponse> responses = userService.findAll().stream()
                .map(userRestMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{publicId}")
    public ResponseEntity<UserResponse> getByPublicId(@PathVariable UUID publicId) {
        User user = userService.findByPublicId(publicId);
        return ResponseEntity.ok(userRestMapper.toResponse(user));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        User user = userRestMapper.toModel(request);
        User saved = userService.create(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(userRestMapper.toResponse(saved));
    }

    @PutMapping("/{publicId}")
    public ResponseEntity<UserResponse> update(@PathVariable UUID publicId, @Valid @RequestBody UpdateUserRequest request) {
        User updatedFields = User.builder()
                .name(request.getName())
                .country(request.getCountry())
                .city(request.getCity())
                .course(request.getCourse())
                .institution(request.getInstitution())
                .build();
        User updated = userService.update(publicId, updatedFields);
        return ResponseEntity.ok(userRestMapper.toResponse(updated));
    }

    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(@PathVariable UUID publicId) {
        userService.delete(publicId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{publicId}/statistics")
    public ResponseEntity<UserStatisticsDto> getStatistics(@PathVariable UUID publicId) {
        UserStatisticsDto statistics = userStatisticsService.getUserStatistics(publicId);
        return ResponseEntity.ok(statistics);
    }
}
