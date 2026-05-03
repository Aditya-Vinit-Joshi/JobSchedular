package com.scheduler.api.controller;

import com.scheduler.common.enums.JobStatus;
import com.scheduler.core.domain.Job;
import com.scheduler.core.domain.User;
import com.scheduler.core.interfaces.IJobService;
import com.scheduler.core.interfaces.IUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final IJobService jobService;
    private final IUserService userService;

    public ApiController(IJobService jobService, IUserService userService) {
        this.jobService = jobService;
        this.userService = userService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats(
            @AuthenticationPrincipal UserDetails userDetails) {

        User currentUser = userService.findByUsername(userDetails.getUsername());
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        List<Job> jobs = isAdmin
                ? jobService.getAllJobs()
                : jobService.getUserJobs(currentUser.getId());

        long pending   = jobs.stream().filter(j -> j.getStatus() == JobStatus.PENDING).count();
        long running   = jobs.stream().filter(j -> j.getStatus() == JobStatus.RUNNING).count();
        long completed = jobs.stream().filter(j -> j.getStatus() == JobStatus.COMPLETED).count();
        long failed    = jobs.stream().filter(j -> j.getStatus() == JobStatus.FAILED).count();
        long cancelled = jobs.stream().filter(j -> j.getStatus() == JobStatus.CANCELLED).count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("total",     jobs.size());
        stats.put("pending",   pending);
        stats.put("running",   running);
        stats.put("completed", completed);
        stats.put("failed",    failed);
        stats.put("cancelled", cancelled);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<Map<String, Object>>> getJobs(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String status) {

        User currentUser = userService.findByUsername(userDetails.getUsername());
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        List<Job> jobs;

        if (status != null && !status.isBlank()) {
            JobStatus jobStatus = JobStatus.valueOf(status.toUpperCase());
            jobs = isAdmin
                    ? jobService.getAllJobsByStatus(jobStatus)
                    : jobService.getUserJobsByStatus(currentUser.getId(), jobStatus);
        } else {
            jobs = isAdmin
                    ? jobService.getAllJobs()
                    : jobService.getUserJobs(currentUser.getId());
        }

        // Map to simple objects for JSON — avoid serialization issues with JPA entities
        List<Map<String, Object>> result = jobs.stream().map(job -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id",          job.getId());
            map.put("name",        job.getName());
            map.put("priority",    job.getPriority().name());
            map.put("status",      job.getStatus().name());
            map.put("retryCount",  job.getRetryCount());
            map.put("maxRetries",  job.getMaxRetries());
            map.put("scheduledAt", job.getScheduledAt().toString());
            map.put("createdAt",   job.getCreatedAt().toString());
            return map;
        }).toList();

        return ResponseEntity.ok(result);
    }
}