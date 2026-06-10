package com.studyrats.interfaces.rest.dto.studygroup;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class JoinGroupRequest {
    @NotBlank
    private String inviteCode;
}
