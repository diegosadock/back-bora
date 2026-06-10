package com.studyrats.interfaces.rest.dto.studygroup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreateGroupMessageRequest {
    @NotBlank(message = "Content is required")
    @Size(max = 1000, message = "Message must not exceed 1000 characters")
    private String content;
}
