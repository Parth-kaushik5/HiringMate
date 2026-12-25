package com.parth.hiringmate.job.source;

import java.util.List;

public interface JobSourceClient {

    String sourceName();

    List<FetchedJob> fetchJobs();
}