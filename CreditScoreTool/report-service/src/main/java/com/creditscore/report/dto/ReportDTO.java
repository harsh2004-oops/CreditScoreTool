package com.creditscore.report.dto;

import com.creditscore.report.entity.Report;

import java.time.LocalDateTime;

public class ReportDTO {
    private final Long id;
    private final Long userId;
    private final String format;
    private final String status;
    private final String errorMessage;
    private final LocalDateTime createdAt;
    private final LocalDateTime completedAt;

    public ReportDTO(Report r) {
        this.id = r.getId(); this.userId = r.getUserId(); this.format = r.getFormat(); this.status = r.getStatus();
        this.errorMessage = r.getErrorMessage(); this.createdAt = r.getCreatedAt(); this.completedAt = r.getCompletedAt();
    }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getFormat() { return format; }
    public String getStatus() { return status; }
    public String getErrorMessage() { return errorMessage; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
