package com.parth.hiringmate.user.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateRequest(
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Full name cannot be blank")
        String fullName,

        @Size(min = 7, max = 20, message = "Phone number must be between 7 and 20 characters")
        @Pattern(regexp = "^[+]?[0-9\\-\\s()]{7,20}$", message = "Phone number format is invalid")
        String phoneNumber
) {
}