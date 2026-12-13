package com.creditscore.common.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/** A calculated credit score. Serializable because it is cached in Redis. */
public class ScoreDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private int score;
    private String rating;
    private int changeFromPrevious;
    private LocalDateTime calculatedAt;

    public ScoreDTO() { }
    public ScoreDTO(Long id, Long userId, int score, String rating, int changeFromPrevious, LocalDateTime calculatedAt) {
        this.id = id; this.userId = userId; this.score = score; this.rating = rating;
        this.changeFromPrevious = changeFromPrevious; this.calculatedAt = calculatedAt;
    }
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
