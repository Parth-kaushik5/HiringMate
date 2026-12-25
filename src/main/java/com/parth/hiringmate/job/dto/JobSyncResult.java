package com.parth.hiringmate.job.dto;

public record JobSyncResult(
        int sourcesProcessed,
        int fetched,
        int saved,
        int skipped,
        int failedSources
) {
}