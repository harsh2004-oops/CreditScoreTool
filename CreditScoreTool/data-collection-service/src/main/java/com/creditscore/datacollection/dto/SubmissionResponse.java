package com.creditscore.datacollection.dto;

public class SubmissionResponse {
    private final Long recordId;
    private final Long userId;
    private final String source;
    private final String status;

    public SubmissionResponse(Long recordId, Long userId, String source, String status) {
        this.recordId = recordId; this.userId = userId; this.source = source; this.status = status;
    }
    public Long getRecordId() { return recordId; }
    public Long getUserId() { return userId; }
    public String getSource() { return source; }
    public String getStatus() { return status; }
}
