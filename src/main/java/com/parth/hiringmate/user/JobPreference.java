package com.parth.hiringmate.user;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "job_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "target_roles", length = 300)
    private String targetRoles;

    @Column(name = "preferred_locations", length = 300)
    private String preferredLocations;

    @Column(columnDefinition = "TEXT")
    private String skills;

    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;

    @Column(name = "open_to_remote", nullable = false)
    private boolean openToRemote;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_timings", nullable = false)
    private JobTiming  jobTimings;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}