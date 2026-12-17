package com.parth.hiringmate.user.dto;

import com.parth.hiringmate.user.Role;
import java.time.Instant;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phoneNumber,
        Role role,
        Instant createdAt,
        Instant updatedAt
) {
}