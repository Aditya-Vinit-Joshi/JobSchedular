package com.scheduler.common.dto;

import com.scheduler.common.enums.Priority;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public class JobSubmitRequest {

    @NotBlank(message = "Job name is required")
    private String name;

    @NotBlank(message = "Command is required")
    private String command;

    @NotNull(message = "Scheduled time is required")
    @Future(message = "Scheduled time must be in the future")
    private LocalDateTime scheduledAt;

    private Priority priority = Priority.MEDIUM;

    @Min(value = 1, message = "Max retries must be at least 1")
    @Max(value = 5, message = "Max retries cannot exceed 5")
    private int maxRetries = 1;

    // --- Getters and Setters ---

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCommand() { return command; }
    public void setCommand(String command) { this.command = command; }

    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public int getMaxRetries() { return maxRetries; }
    public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }
}