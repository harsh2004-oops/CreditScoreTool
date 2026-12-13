package com.creditscore.scoring.controller;

import com.creditscore.common.dto.ScoreDTO;
import com.creditscore.common.security.AccessGuard;
import com.creditscore.scoring.dto.NotificationDTO;
import com.creditscore.scoring.service.CreditScoringService;
import com.creditscore.scoring.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/scores")
public class CreditScoreController {

    private final CreditScoringService scoringService;
    private final NotificationService notificationService;

    public CreditScoreController(CreditScoringService scoringService, NotificationService notificationService) {
        this.scoringService = scoringService;
        this.notificationService = notificationService;
    }

    @GetMapping("/{userId}/latest")
    public ScoreDTO latest(@PathVariable Long userId) {
        AccessGuard.requireSelfOrOfficer(userId);
        return scoringService.getLatest(userId);
    }

    @GetMapping("/{userId}/history")
    public List<ScoreDTO> history(@PathVariable Long userId) {
        AccessGuard.requireSelfOrOfficer(userId);
        return scoringService.getHistory(userId);
    }

    @GetMapping("/{userId}/notifications")
    public List<NotificationDTO> notifications(@PathVariable Long userId) {
        AccessGuard.requireSelfOrOfficer(userId);
        return notificationService.list(userId);
    }

    @PutMapping("/{userId}/notifications/read")
    public ResponseEntity<Void> markRead(@PathVariable Long userId) {
        AccessGuard.requireSelfOrOfficer(userId);
        notificationService.markAllSeen(userId);
        return ResponseEntity.noContent().build();
    }

    /** Officers only: erase a customer's score data (e.g. a GDPR erasure request). */
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<Void> delete(@PathVariable Long userId) {
        scoringService.deleteScores(userId);
        return ResponseEntity.noContent().build();
    }
}
