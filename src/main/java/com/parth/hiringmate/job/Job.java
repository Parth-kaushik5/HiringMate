package com.parth.hiringmate.job;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "jobs",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_jobs_source_external_id",
                columnNames = {"source", "external_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String source;

    @Column(name = "external_id", nullable = false, length = 150)
    private String externalId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(nullable = false, length = 150)
    private String company;

    @Column(length = 250)
    private String location;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "apply_url", columnDefinition = "TEXT", nullable = false)
    private String applyUrl;

    @Column(name = "posted_at")
    private Instant postedAt;

    @Column(name = "fetched_at", nullable = false, updatable = false)
    private Instant fetchedAt;
}