package com.parth.hiringmate.job;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    boolean existsBySourceAndExternalId(String source, String externalId);

    List<Job> findTop50ByOrderByFetchedAtDesc();
}