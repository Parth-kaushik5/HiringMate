package com.parth.hiringmate.user.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateResumeRequest(
        @Size(min = 2, max = 100, message = "Label must be between 2 and 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Label cannot be blank")
        String label,

        @Size(max = 20000, message = "Resume content cannot exceed 20,000 characters")
        @Pattern(regexp = "(?s).*\\S.*", message = "Resume content cannot be blank")
        String content,

        Boolean active
) {
}