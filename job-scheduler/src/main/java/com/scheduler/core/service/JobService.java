package com.scheduler.core.service;

import com.scheduler.common.dto.JobSubmitRequest;
import com.scheduler.common.enums.JobStatus;
import com.scheduler.core.domain.Job;
import com.scheduler.core.domain.User;
import com.scheduler.core.interfaces.IJobService;
import com.scheduler.infrastructure.repository.JobRepository;
import com.scheduler.infrastructure.repository.UserRepository;
import com.scheduler.infrastructure.security.EncryptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobService implements IJobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final EncryptionService encryptionService;

    public JobService(JobRepository jobRepository,
                      UserRepository userRepository,
                      EncryptionService encryptionService) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.encryptionService = encryptionService;
    }

    @Override
    @Transactional
    public Job submitJob(JobSubmitRequest request, Long userId) {
        // Find the user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Encrypt the command before storing
        String encryptedCommand = encryptionService.encrypt(request.getCommand());

        // Build the job
        Job job = new Job();
        job.setUser(user);
        job.setName(request.getName());
        job.setCommandEncrypted(encryptedCommand);
        job.setScheduledAt(request.getScheduledAt());
        job.setPriority(request.getPriority());
        job.setMaxRetries(request.getMaxRetries());
        job.setStatus(JobStatus.PENDING);
        job.setRetryCount(0);
        job.setCreatedAt(LocalDateTime.now());
        job.setUpdatedAt(LocalDateTime.now());

        return jobRepository.save(job);
    }

    @Override
    @Transactional
    public Job cancelJob(Long jobId, Long userId, boolean isAdmin) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // Check ownership — users can only cancel their own jobs
        if (!isAdmin && !job.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to cancel this job");
        }

        // Cancel based on current status
        if (job.getStatus() == JobStatus.PENDING) {
            job.setStatus(JobStatus.CANCELLED);
        } else if (job.getStatus() == JobStatus.RUNNING) {
            job.setStatus(JobStatus.CANCELLED_WHILE_RUNNING);
        } else {
            throw new RuntimeException(
                "Job cannot be cancelled — current status: " + job.getStatus()
            );
        }

        job.setUpdatedAt(LocalDateTime.now());
        return jobRepository.save(job);
    }

    @Override
    public List<Job> getUserJobs(Long userId) {
        return jobRepository.findByUserId(userId);
    }

    @Override
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    @Override
    public List<Job> getUserJobsByStatus(Long userId, JobStatus status) {
        return jobRepository.findByUserIdAndStatus(userId, status);
    }

    @Override
    public Job getJobById(Long jobId, Long userId, boolean isAdmin) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // Users can only see their own jobs
        if (!isAdmin && !job.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not authorized to view this job");
        }

        return job;
    }

    @Override
    public List<Job> getAllJobsByStatus(JobStatus status) {
        return jobRepository.findByStatus(status);
    }
}