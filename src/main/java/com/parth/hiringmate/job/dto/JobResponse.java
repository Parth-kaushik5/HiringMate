package com.parth.hiringmate.job.dto;

import java.time.Instant;

public record JobResponse(
        Long id,
        String source,
        String externalId,
        String title,
        String company,
        String location,
        String applyUrl,
        Instant postedAt,
        Instant fetchedAt
) {
}