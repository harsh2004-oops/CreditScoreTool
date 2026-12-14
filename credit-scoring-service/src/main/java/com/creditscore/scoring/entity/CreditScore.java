package com.creditscore.scoring.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_scores", indexes = @Index(name = "idx_score_user", columnList = "user_id"))
public class CreditScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false, length = 20)
    private String rating;

    @Column(name = "change_from_previous", nullable = false)
    private int changeFromPrevious;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }
    public int getChangeFromPrevious() { return changeFromPrevious; }
    public void setChangeFromPrevious(int changeFromPrevious) { this.changeFromPrevious = changeFromPrevious; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
}
