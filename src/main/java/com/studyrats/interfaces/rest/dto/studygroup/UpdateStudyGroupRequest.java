package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.Data;

@Data
public class UpdateStudyGroupRequest {
    private String name;
    private String description;
    private String visibility;
}
