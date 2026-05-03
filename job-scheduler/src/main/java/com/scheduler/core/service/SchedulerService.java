package com.scheduler.core.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cglib.core.Local;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scheduler.common.enums.JobStatus;
import com.scheduler.core.domain.ExecutionLog;
import com.scheduler.core.domain.Job;
import com.scheduler.core.interfaces.IExecutionService;
import com.scheduler.infrastructure.repository.ExecutionLogRepository;
import com.scheduler.infrastructure.repository.JobRepository;
import com.scheduler.infrastructure.security.EncryptionService;

@Service
public class SchedulerService {
    private static final Logger logger = LoggerFactory.getLogger(SchedulerService.class);
    
    private final JobRepository jobRepository;
    private final ExecutionLogRepository executionLogRepository;
    private final EncryptionService encryptionService;
    private final IExecutionService executionService;

    private final ExecutorService workerPool = Executors.newVirtualThreadPerTaskExecutor();

    public SchedulerService(JobRepository jobRepository,
                            ExecutionLogRepository executionLogRepository,
                            EncryptionService encryptionService,
                            IExecutionService executionService) {
        this.jobRepository = jobRepository;
        this.executionLogRepository = executionLogRepository;
        this.encryptionService = encryptionService;
        this.executionService = executionService;
    }

    @Scheduled(fixedDelay = 10000)
    public void pollForDueJobs() {
        logger.info("Polling for due jobs at {}", LocalDateTime.now());

        Optional<Job> jobOpt;
        while ((jobOpt = jobRepository.claimNextJob()).isPresent()) {
            Job job = jobOpt.get();
            workerPool.submit(() -> processJob(job));
        }
    }

    @Scheduled(fixedDelay = 300000)
    public void recoverStuckJobs() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(30);
        List<Job> stuckJobs = jobRepository.findStuckJobs(cutoff);
        for (Job job : stuckJobs) {
            logger.warn("Recovering stuck job {}", job.getId());
            job.setStatus(JobStatus.PENDING);
            job.setUpdatedAt(LocalDateTime.now());
            jobRepository.save(job);
        }
    }

    @Transactional
    public void processJob(Job job) {
        logger.info("Processing job {} - {}", job.getId(), job.getName());

        job.setStatus(JobStatus.RUNNING);
        job.setUpdatedAt(LocalDateTime.now());
        jobRepository.save(job);

        try {
            String decryptCommand = encryptionService.decrypt(job.getCommandEncrypted());
            ExecutionLog log = executionService.execute(job, decryptCommand);
            executionLogRepository.save(log);

            if (log.getStatus() == JobStatus.COMPLETED) {
                // Job succeeded
                job.setStatus(JobStatus.COMPLETED);
                logger.info("Job completed successfully: {}", job.getId());

            } else {
                // Job failed — check if we should retry
                handleFailure(job, log);
            }
        } catch(Exception e) {
            logger.error("Unexpected error while processing job {}: {}", job.getId(), e.getMessage());
            job.setStatus(JobStatus.FAILED);
        }

        job.setUpdatedAt(LocalDateTime.now());
        jobRepository.save(job);
    }


    private void handleFailure(Job job, ExecutionLog log) {
        int currentRetries = job.getRetryCount();
        int maxRetries = job.getMaxRetries();

        if (currentRetries < maxRetries) {
            long backoffMinutes = (long) Math.pow(2, currentRetries + 1);
            LocalDateTime retryAt = LocalDateTime.now().plusMinutes(backoffMinutes);

            job.setRetryCount(currentRetries + 1);
            job.setStatus(JobStatus.PENDING);
            job.setScheduledAt(retryAt);

            logger.warn("Job {} failed. Retry {}/{} scheduled at {}", job.getId(), currentRetries + 1, maxRetries, retryAt);
        } else {
            job.setStatus(JobStatus.FAILED);
            logger.error("Job {} permanently failed after {} retries",
                    job.getId(), maxRetries);
        }
    }
    
}
