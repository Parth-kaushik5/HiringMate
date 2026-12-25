package com.parth.hiringmate.job.source;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class GreenhouseJobClient implements JobSourceClient {

    private static final String SOURCE_NAME = "GREENHOUSE";
    private static final String BASE_URL = "https://boards-api.greenhouse.io";

    private final RestClient restClient;
    private final List<String> boardTokens;

    public GreenhouseJobClient(
            RestClient.Builder restClientBuilder,
            @Value("${hiringmate.jobs.greenhouse.boards:stripe,databricks}") List<String> boardTokens
    ) {
        this.restClient = restClientBuilder
                .baseUrl(BASE_URL)
                .build();
        this.boardTokens = boardTokens;
    }

    @Override
    public String sourceName() {
        return SOURCE_NAME;
    }

    @Override
    public List<FetchedJob> fetchJobs() {
        List<FetchedJob> results = new ArrayList<>();

        for (String rawToken : boardTokens) {
            String boardToken = rawToken.trim();
            if (boardToken.isEmpty()) {
                continue;
            }

            try {
                GreenhouseJobsResponse response = restClient.get()
                        .uri("/v1/boards/{boardToken}/jobs?content=true", boardToken)
                        .retrieve()
                        .body(GreenhouseJobsResponse.class);

                if (response == null || response.jobs() == null) {
                    continue;
                }

                for (GreenhouseJobsResponse.GreenhouseJob raw : response.jobs()) {
                    results.add(toFetchedJob(boardToken, raw));
                }

                log.info("Fetched {} jobs from Greenhouse board '{}'", response.jobs().size(), boardToken);
            } catch (Exception ex) {
                log.warn("Failed fetching Greenhouse board '{}': {}", boardToken, ex.getMessage());
            }
        }

        return results;
    }

    private FetchedJob toFetchedJob(String boardToken, GreenhouseJobsResponse.GreenhouseJob raw) {
        String company = (raw.companyName() != null && !raw.companyName().isBlank())
                ? raw.companyName().trim()
                : boardToken;

        String location = (raw.location() != null) ? raw.location().name() : null;

        Instant postedAt = null;
        if (raw.firstPublished() != null) {
            postedAt = raw.firstPublished().toInstant();
        } else if (raw.updatedAt() != null) {
            postedAt = raw.updatedAt().toInstant();
        }

        return new FetchedJob(
                SOURCE_NAME,
                raw.id() != null ? String.valueOf(raw.id()) : null,
                raw.title(),
                company,
                location,
                raw.content(),
                raw.absoluteUrl(),
                postedAt
        );
    }
}