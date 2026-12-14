package com.creditscore.scoring.dto;

import java.time.LocalDateTime;

public class NotificationDTO {
    private final Long id;
    private final String message;
    private final boolean seen;
    private final LocalDateTime createdAt;

    public NotificationDTO(Long id, String message, boolean seen, LocalDateTime createdAt) {
        this.id = id; this.message = message; this.seen = seen; this.createdAt = createdAt;
    }
    public Long getId() { return id; }
    public String getMessage() { return message; }
    public boolean isSeen() { return seen; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
