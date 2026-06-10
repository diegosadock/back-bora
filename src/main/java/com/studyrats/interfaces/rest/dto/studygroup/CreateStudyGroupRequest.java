package com.studyrats.interfaces.rest.dto.studygroup;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateStudyGroupRequest {
    @NotBlank
    private String name;
    private String description;
    @NotBlank
    private String visibility;
}
