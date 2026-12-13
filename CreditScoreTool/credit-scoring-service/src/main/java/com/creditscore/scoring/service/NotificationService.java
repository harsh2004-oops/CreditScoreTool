package com.creditscore.scoring.service;

import com.creditscore.scoring.dto.NotificationDTO;
import com.creditscore.scoring.entity.Notification;
import com.creditscore.scoring.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository repository;
    private final EmailService emailService;

    public NotificationService(NotificationRepository repository, EmailService emailService) {
        this.repository = repository;
        this.emailService = emailService;
    }

    /** Creates the in-app notification and, when we know the address, an email. */
    @Transactional
    public void sendScoreChangeAlert(Long userId, String email, int oldScore, int newScore) {
        int diff = newScore - oldScore;
        String message = "Your credit score " + (diff > 0 ? "increased" : "decreased") + " from " + oldScore
                + " to " + newScore + " (" + (diff > 0 ? "+" : "") + diff + ").";

        Notification n = new Notification();
        n.setUserId(userId);
        n.setMessage(message);
        repository.save(n);

        if (email != null && !email.isEmpty()) {
            emailService.send(email, "Credit score alert", message);
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> list(Long userId) {
        return repository.findTop50ByUserIdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(n -> new NotificationDTO(n.getId(), n.getMessage(), n.isSeen(), n.getCreatedAt()))
                .collect(Collectors.toList());
    }

    @Transactional
    public int markAllSeen(Long userId) { return repository.markAllSeen(userId); }
}
