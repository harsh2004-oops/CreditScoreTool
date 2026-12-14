package com.creditscore.datacollection.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

/** Audit trail of every submission. The raw payload is stored AES-256 encrypted. */
@Entity
@Table(name = "financial_records")
public class FinancialRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 30)
    private String source;

    @Column(name = "encrypted_payload", columnDefinition = "LONGTEXT")
    private String encryptedPayload;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getEncryptedPayload() { return encryptedPayload; }
    public void setEncryptedPayload(String encryptedPayload) { this.encryptedPayload = encryptedPayload; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
