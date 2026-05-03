package com.scheduler.core.interfaces;

import com.scheduler.common.dto.JobSubmitRequest;
import com.scheduler.common.enums.JobStatus;
import com.scheduler.core.domain.Job;

import java.util.List;

public interface IJobService {
    Job submitJob(JobSubmitRequest request, Long userId);
    Job cancelJob(Long jobId, Long userId, boolean isAdmin);
    List<Job> getUserJobs(Long userId);
    List<Job> getAllJobs();
    List<Job> getUserJobsByStatus(Long userId, JobStatus status);
    Job getJobById(Long jobId, Long userId, boolean isAdmin);
    List<Job> getAllJobsByStatus(JobStatus status);
}