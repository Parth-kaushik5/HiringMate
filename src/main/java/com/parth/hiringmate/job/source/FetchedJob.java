package com.parth.hiringmate.job.source;

import java.time.Instant;

public record FetchedJob(
        String source,
        String externalId,
        String title,
        String company,
        String location,
        String description,
        String applyUrl,
        Instant postedAt
) {
}