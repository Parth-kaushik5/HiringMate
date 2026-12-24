package com.parth.hiringmate.user.dto;

import com.parth.hiringmate.user.JobTiming;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JobPreferenceRequest(
        @Size(max = 300, message = "Target roles cannot exceed 300 characters")
        String targetRoles,

        @Size(max = 300, message = "Preferred locations cannot exceed 300 characters")
        String preferredLocations,

        @Size(max = 5000, message = "Skills cannot exceed 5,000 characters")
        String skills,

        @Min(value = 0, message = "Years of experience cannot be negative")
        @Max(value = 50, message = "Years of experience cannot exceed 50")
        Integer yearsOfExperience,

        @NotNull(message = "openToRemote is required")
        Boolean openToRemote,

        @NotNull(message = "jobTimings is required (DAY, NIGHT, or FLEXIBLE)")
        JobTiming jobTimings
) {
}