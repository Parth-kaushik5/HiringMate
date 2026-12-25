package com.parth.hiringmate.job;

import com.parth.hiringmate.ingestion.JobDedupService;
import com.parth.hiringmate.job.dto.JobResponse;
import com.parth.hiringmate.job.dto.JobSyncResult;
import com.parth.hiringmate.job.source.FetchedJob;
import com.parth.hiringmate.job.source.JobSourceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobIngestionService {

    private final List<JobSourceClient> jobSourceClients;
    private final JobRepository jobRepository;
    private final JobDedupService jobDedupService;

    public JobSyncResult syncAll() {
        int fetched = 0;
        int saved = 0;
        int skipped = 0;
        int failedSources = 0;

        for (JobSourceClient sourceClient : jobSourceClients) {
            List<FetchedJob> jobs;
            try {
                jobs = sourceClient.fetchJobs();
            } catch (Exception ex) {
                failedSources++;
                log.error("Failed syncing source '{}'", sourceClient.sourceName(), ex);
                continue;
            }

            for (FetchedJob incoming : jobs) {
                fetched++;

                if (!isValid(incoming)) {
                    skipped++;
                    continue;
                }

                String source = truncate(incoming.source().trim(), 30);
                String externalId = truncate(incoming.externalId().trim(), 150);

                // Redis fast deduplication check will plug right in front of this DB check next
//                if (jobRepository.existsBySourceAndExternalId(source, externalId)) {
//                    skipped++;
//                    continue;
//                }
//
//                Job job = Job.builder()
//                        .source(source)
//                        .externalId(externalId)
//                        .title(truncate(incoming.title().trim(), 300))
//                        .company(truncate(incoming.company().trim(), 150))
//                        .location(incoming.location() != null ? truncate(incoming.location().trim(), 250) : null)
//                        .description(incoming.description())
//                        .applyUrl(incoming.applyUrl().trim())
//                        .postedAt(incoming.postedAt())
//                        .fetchedAt(Instant.now())
//                        .build();
//
//                try {
//                    jobRepository.save(job);
//                    saved++;
//                } catch (DataIntegrityViolationException ex) {
//                    // Safety net if a concurrent sync inserted the same (source, external_id)
//                    skipped++;
//                } pre redis

                if (jobDedupService.isSeen(source, externalId)) {
                    skipped++;
                    continue;
                }

                if (jobRepository.existsBySourceAndExternalId(source, externalId)) {
                    jobDedupService.markSeen(source, externalId);
                    skipped++;
                    continue;
                }

                Job job = Job.builder()
                        .source(source)
                        .externalId(externalId)
                        .title(truncate(incoming.title().trim(), 300))
                        .company(truncate(incoming.company().trim(), 150))
                        .location(incoming.location() != null ? truncate(incoming.location().trim(), 250) : null)
                        .description(incoming.description())
                        .applyUrl(incoming.applyUrl().trim())
                        .postedAt(incoming.postedAt())
                        .fetchedAt(Instant.now())
                        .build();

                try {
                    jobRepository.save(job);
                    jobDedupService.markSeen(source, externalId);
                    saved++;
                } catch (DataIntegrityViolationException ex) {
                    // Safety net if a concurrent sync inserted the same (source, external_id)
                    jobDedupService.markSeen(source, externalId);
                    skipped++;
                }
            }
        }

        JobSyncResult result = new JobSyncResult(
                jobSourceClients.size(),
                fetched,
                saved,
                skipped,
                failedSources
        );
        log.info("Job sync completed: {}", result);
        return result;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getLatestJobs() {
        List<Job> jobs = jobRepository.findTop50ByOrderByFetchedAtDesc();
        List<JobResponse> responses = new ArrayList<>();
        for (Job job : jobs) {
            responses.add(toResponse(job));
        }
        return responses;
    }

    private boolean isValid(FetchedJob job) {
        return job != null
                && hasText(job.source())
                && hasText(job.externalId())
                && hasText(job.title())
                && hasText(job.company())
                && hasText(job.applyUrl());
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String truncate(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private JobResponse toResponse(Job job) {
        return new JobResponse(
                job.getId(),
                job.getSource(),
                job.getExternalId(),
                job.getTitle(),
                job.getCompany(),
                job.getLocation(),
                job.getApplyUrl(),
                job.getPostedAt(),
                job.getFetchedAt()
        );
    }
}