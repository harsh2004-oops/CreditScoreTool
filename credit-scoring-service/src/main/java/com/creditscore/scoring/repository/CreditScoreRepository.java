package com.creditscore.scoring.repository;

import com.creditscore.scoring.entity.CreditScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CreditScoreRepository extends JpaRepository<CreditScore, Long> {
    Optional<CreditScore> findFirstByUserIdOrderByCalculatedAtDescIdDesc(Long userId);
    List<CreditScore> findByUserIdOrderByCalculatedAtAscIdAsc(Long userId);
    void deleteByUserId(Long userId);
}
