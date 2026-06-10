package com.studyrats.interfaces.rest.dto.auth;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticatedUserResponse {
    private UUID publicId;
    private String name;
    private String email;
    private String country;
    private String city;
    private String course;
    private String institution;
}
