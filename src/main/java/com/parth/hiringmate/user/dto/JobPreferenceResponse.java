package com.parth.hiringmate.user.dto;

import com.parth.hiringmate.user.JobTiming;

import java.time.Instant;

public record JobPreferenceResponse(
        Long id,
        String targetRoles,
        String preferredLocations,
        String skills,
        Integer yearsOfExperience,
        boolean openToRemote,
        JobTiming jobTimings,
        Instant createdAt,
        Instant updatedAt
) {
}