package com.scheduler.api.controller;

import com.scheduler.common.dto.JobSubmitRequest;
import com.scheduler.common.enums.JobStatus;
import com.scheduler.core.domain.Job;
import com.scheduler.core.domain.User;
import com.scheduler.core.interfaces.IJobService;
import com.scheduler.core.interfaces.IUserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/jobs")
public class JobController {

    private final IJobService jobService;
    private final IUserService userService;

    public JobController(IJobService jobService, IUserService userService) {
        this.jobService = jobService;
        this.userService = userService;
    }

    // -------------------------------------------------------
    // LIST JOBS
    // -------------------------------------------------------

    @GetMapping
    public String listJobs(
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        User currentUser = userService.findByUsername(userDetails.getUsername());
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        List<Job> jobs;

        if (status != null && !status.isBlank()) {
            JobStatus jobStatus = JobStatus.valueOf(status.toUpperCase());
            if (isAdmin) {
                jobs = jobService.getAllJobsByStatus(jobStatus);
            } else {
                jobs = jobService.getUserJobsByStatus(currentUser.getId(), jobStatus);
            }
        } else {
            if (isAdmin) {
                jobs = jobService.getAllJobs();
            } else {
                jobs = jobService.getUserJobs(currentUser.getId());
            }
        }

        model.addAttribute("jobs", jobs);
        model.addAttribute("currentStatus", status);
        model.addAttribute("isAdmin", isAdmin);
        return "jobs/list";
    }

    // -------------------------------------------------------
    // SUBMIT JOB
    // -------------------------------------------------------

    @GetMapping("/submit")
    public String submitJobPage(Model model) {
        model.addAttribute("jobSubmitRequest", new JobSubmitRequest());
        return "jobs/submit";
    }

    @PostMapping("/submit")
    public String submitJob(
            @Valid @ModelAttribute("jobSubmitRequest") JobSubmitRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "jobs/submit";
        }

        try {
            User currentUser = userService.findByUsername(userDetails.getUsername());
            jobService.submitJob(request, currentUser.getId());
            return "redirect:/jobs?success=true";

        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "jobs/submit";
        }
    }

    @GetMapping("/{id}")
    public String jobDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        User currentUser = userService.findByUsername(userDetails.getUsername());
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        Job job = jobService.getJobById(id, currentUser.getId(), isAdmin);
        model.addAttribute("job", job);
        return "jobs/detail";
    }

    // -------------------------------------------------------
    // CANCEL JOB
    // -------------------------------------------------------

    @PostMapping("/{id}/cancel")
    public String cancelJob(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        User currentUser = userService.findByUsername(userDetails.getUsername());
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        jobService.cancelJob(id, currentUser.getId(), isAdmin);
        return "redirect:/jobs";
    }
}