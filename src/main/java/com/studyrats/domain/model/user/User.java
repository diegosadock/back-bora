package com.studyrats.domain.model.user;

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
public class User {
    private Long id;
    private UUID publicId;
    private String name;
    private String email;
    private String password;
    private String country;
    private String city;
    private String course;
    private String institution;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
