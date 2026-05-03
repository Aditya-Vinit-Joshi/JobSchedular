package com.scheduler.api.controller;

import com.scheduler.common.enums.JobStatus;
import com.scheduler.core.domain.Job;
import com.scheduler.core.domain.User;
import com.scheduler.core.interfaces.IJobService;
import com.scheduler.core.interfaces.IUserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final IJobService jobService;
    private final IUserService userService;

    public DashboardController(IJobService jobService, IUserService userService) {
        this.jobService = jobService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        User currentUser = userService.findByUsername(userDetails.getUsername());
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        List<Job> jobs = isAdmin
                ? jobService.getAllJobs()
                : jobService.getUserJobs(currentUser.getId());

        long pending = jobs.stream()
                .filter(j -> j.getStatus() == JobStatus.PENDING).count();
        long running = jobs.stream()
                .filter(j -> j.getStatus() == JobStatus.RUNNING).count();
        long completed = jobs.stream()
                .filter(j -> j.getStatus() == JobStatus.COMPLETED).count();
        long failed = jobs.stream()
                .filter(j -> j.getStatus() == JobStatus.FAILED).count();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("totalJobs", jobs.size());
        model.addAttribute("pendingJobs", pending);
        model.addAttribute("runningJobs", running);
        model.addAttribute("completedJobs", completed);
        model.addAttribute("failedJobs", failed);
        model.addAttribute("recentJobs", jobs.stream().limit(5).toList());

        return "dashboard";
    }
}