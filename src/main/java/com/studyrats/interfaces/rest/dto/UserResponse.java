package com.studyrats.interfaces.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private UUID publicId;
    private String name;
    private String email;
    private String country;
    private String city;
    private String course;
    private String institution;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
