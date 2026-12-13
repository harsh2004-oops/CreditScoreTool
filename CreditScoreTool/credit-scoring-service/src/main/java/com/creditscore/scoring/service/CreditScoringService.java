package com.creditscore.scoring.service;

import com.creditscore.common.dto.ScoreDTO;
import com.creditscore.common.event.FinancialDataEvent;
import com.creditscore.common.exception.CreditScoreNotFoundException;
import com.creditscore.scoring.entity.CreditScore;
import com.creditscore.scoring.repository.CreditScoreRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CreditScoringService {

    private static final Logger log = LogManager.getLogger(CreditScoringService.class);

    private final CreditScoreRepository repository;
    private final ScoreCalculator calculator;
    private final NotificationService notificationService;
    private final int alertThreshold;

    public CreditScoringService(CreditScoreRepository repository, ScoreCalculator calculator,
                                NotificationService notificationService,
                                @Value("${app.alert.threshold:20}") int alertThreshold) {
        this.repository = repository;
        this.calculator = calculator;
        this.notificationService = notificationService;
        this.alertThreshold = alertThreshold;
    }

    /**
     * Calculates and stores a new score, then refreshes the Redis cache:
     * @CachePut updates the "latest" entry, @CacheEvict drops the stale history entry.
     */
    @Transactional
    @Caching(put = @CachePut(value = "latestScore", key = "#event.userId"),
             evict = @CacheEvict(value = "scoreHistory", key = "#event.userId"))
    public ScoreDTO processFinancialData(FinancialDataEvent event) {
        Optional<CreditScore> previous = repository.findFirstByUserIdOrderByCalculatedAtDescIdDesc(event.getUserId());

        int score = calculator.calculate(event);
        int change = previous.map(p -> score - p.getScore()).orElse(0);

        CreditScore entity = new CreditScore();
        entity.setUserId(event.getUserId());
        entity.setScore(score);
        entity.setRating(calculator.rating(score));
        entity.setChangeFromPrevious(change);
        entity.setCalculatedAt(LocalDateTime.now());
        entity = repository.save(entity);

        log.info("User {} score {} (change {})", event.getUserId(), score, change);
        if (previous.isPresent() && Math.abs(change) >= alertThreshold) {
            notificationService.sendScoreChangeAlert(event.getUserId(), event.getEmailId(), previous.get().getScore(), score);
        }
        return toDto(entity);
    }

    /** Served from Redis when present, otherwise loaded from MySQL and cached. */
    @Cacheable(value = "latestScore", key = "#userId")
    @Transactional(readOnly = true)
    public ScoreDTO getLatest(Long userId) {
        return repository.findFirstByUserIdOrderByCalculatedAtDescIdDesc(userId)
                .map(this::toDto)
                .orElseThrow(() -> new CreditScoreNotFoundException("No credit score for user " + userId));
    }

    @Cacheable(value = "scoreHistory", key = "#userId")
    @Transactional(readOnly = true)
    public ArrayList<ScoreDTO> getHistory(Long userId) {
        List<CreditScore> all = repository.findByUserIdOrderByCalculatedAtAscIdAsc(userId);
        ArrayList<ScoreDTO> result = new ArrayList<>();
        all.forEach(s -> result.add(toDto(s)));
        return result;
    }

    /** Removes the data from MySQL and from both Redis caches. */
    @Transactional
    @CacheEvict(value = {"latestScore", "scoreHistory"}, key = "#userId")
    public void deleteScores(Long userId) {
        repository.deleteByUserId(userId);
    }

    private ScoreDTO toDto(CreditScore s) {
        return new ScoreDTO(s.getId(), s.getUserId(), s.getScore(), s.getRating(), s.getChangeFromPrevious(), s.getCalculatedAt());
    }
}
