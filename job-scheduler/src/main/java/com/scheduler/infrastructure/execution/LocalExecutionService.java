package com.scheduler.infrastructure.execution;

import com.scheduler.common.enums.JobStatus;
import com.scheduler.core.domain.ExecutionLog;
import com.scheduler.core.domain.Job;
import com.scheduler.core.interfaces.IExecutionService;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class LocalExecutionService implements IExecutionService {

    @Override
public ExecutionLog execute(Job job, String decryptedCommand) {

    ExecutionLog log = new ExecutionLog();
    log.setJob(job);
    log.setAttempt(job.getRetryCount() + 1);
    log.setStartedAt(LocalDateTime.now());

    try {
        // On Windows, wrap command with cmd /c to support built-in commands
        String os = System.getProperty("os.name").toLowerCase();
        ProcessBuilder processBuilder;

        if (os.contains("win")) {
            processBuilder = new ProcessBuilder("cmd", "/c", decryptedCommand);
        } else {
            processBuilder = new ProcessBuilder("sh", "-c", decryptedCommand);
        }

        processBuilder.redirectErrorStream(false);
        Process process = processBuilder.start();

        StringBuilder stdout = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                stdout.append(line).append("\n");
            }
        }

        StringBuilder stderr = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getErrorStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                stderr.append(line).append("\n");
            }
        }

        int exitCode = process.waitFor();

        log.setStdout(stdout.toString());
        log.setStderr(stderr.toString());
        log.setExitCode(exitCode);
        log.setCompletedAt(LocalDateTime.now());
        log.setDurationMs(log.getStartedAt().until(log.getCompletedAt(), ChronoUnit.MILLIS));

        if (exitCode == 0) {
            log.setStatus(JobStatus.COMPLETED);
        } else {
            log.setStatus(JobStatus.FAILED);
        }

    } catch (Exception e) {
        log.setStderr(e.getMessage());
        log.setExitCode(-1);
        log.setCompletedAt(LocalDateTime.now());
        log.setDurationMs(log.getStartedAt().until(log.getCompletedAt(), ChronoUnit.MILLIS));
        log.setStatus(JobStatus.FAILED);
    }

    return log;
}
}