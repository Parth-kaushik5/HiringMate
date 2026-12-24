package com.parth.hiringmate.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateResumeRequest(
        @NotBlank(message = "Label is required")
        @Size(min = 2, max = 100, message = "Label must be between 2 and 100 characters")
        String label,

        @NotBlank(message = "Resume content is required")
        @Size(max = 20000, message = "Resume content cannot exceed 20,000 characters")
        String content
) {
}