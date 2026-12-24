package com.parth.hiringmate.user.dto;

import java.time.Instant;

public record ResumeResponse(
        Long id,
        String label,
        String content,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}