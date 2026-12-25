package com.parth.hiringmate.job.source;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GreenhouseJobsResponse(
        List<GreenhouseJob> jobs
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GreenhouseJob(
            Long id,
            String title,
            @JsonProperty("company_name") String companyName,
            Location location,
            @JsonProperty("absolute_url") String absoluteUrl,
            String content,
            @JsonProperty("updated_at") OffsetDateTime updatedAt,
            @JsonProperty("first_published") OffsetDateTime firstPublished
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Location(
            String name
    ) {
    }
}