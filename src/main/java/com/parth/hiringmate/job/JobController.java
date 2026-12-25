package com.parth.hiringmate.job;

import com.parth.hiringmate.job.dto.JobResponse;
import com.parth.hiringmate.job.dto.JobSyncResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobIngestionService jobIngestionService;

    @PostMapping("/sync")
    public ResponseEntity<JobSyncResult> syncJobs() {
        return ResponseEntity.ok(jobIngestionService.syncAll());
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> getLatestJobs() {
        return ResponseEntity.ok(jobIngestionService.getLatestJobs());
    }
}