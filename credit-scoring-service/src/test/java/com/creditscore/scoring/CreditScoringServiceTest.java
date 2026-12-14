package com.creditscore.scoring;

import com.creditscore.common.dto.ScoreDTO;
import com.creditscore.common.event.FinancialDataEvent;
import com.creditscore.common.exception.CreditScoreNotFoundException;
import com.creditscore.scoring.entity.CreditScore;
import com.creditscore.scoring.repository.CreditScoreRepository;
import com.creditscore.scoring.service.CreditScoringService;
import com.creditscore.scoring.service.NotificationService;
import com.creditscore.scoring.service.ScoreCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreditScoringServiceTest {

    @Mock private CreditScoreRepository repository;
    @Mock private NotificationService notificationService;

    private CreditScoringService service;

    @BeforeEach
    void setUp() { service = new CreditScoringService(repository, new ScoreCalculator(), notificationService, 20); }

    private FinancialDataEvent perfectEvent() {
        FinancialDataEvent e = new FinancialDataEvent();
        e.setUserId(1L); e.setEmailId("a@b.com");
        e.setMonthlyIncome(8000); e.setTotalDebt(0); e.setCreditLimit(20000); e.setCreditUsed(0);
        e.setOnTimePayments(100); e.setLatePayments(0); e.setAccountAgeMonths(240); e.setHardInquiries(0);
        return e;
    }

    private void stubSave() {
        when(repository.save(any(CreditScore.class))).thenAnswer(inv -> { CreditScore c = inv.getArgument(0); c.setId(10L); return c; });
    }

    @Test
    void firstScoreIsStoredWithoutAlert() {
        when(repository.findFirstByUserIdOrderByCalculatedAtDescIdDesc(1L)).thenReturn(Optional.empty());
        stubSave();

        ScoreDTO dto = service.processFinancialData(perfectEvent());

        assertEquals(850, dto.getScore());
        assertEquals(0, dto.getChangeFromPrevious());
        verifyNoInteractions(notificationService);
    }

    @Test
    void bigChangeTriggersAlert() {
        CreditScore old = new CreditScore();
        old.setScore(600);
        when(repository.findFirstByUserIdOrderByCalculatedAtDescIdDesc(1L)).thenReturn(Optional.of(old));
        stubSave();

        ScoreDTO dto = service.processFinancialData(perfectEvent());

        assertEquals(250, dto.getChangeFromPrevious());
        verify(notificationService).sendScoreChangeAlert(eq(1L), eq("a@b.com"), eq(600), eq(850));
    }

    @Test
    void smallChangeDoesNotTriggerAlert() {
        CreditScore old = new CreditScore();
        old.setScore(845);
        when(repository.findFirstByUserIdOrderByCalculatedAtDescIdDesc(1L)).thenReturn(Optional.of(old));
        stubSave();

        service.processFinancialData(perfectEvent());

        verify(notificationService, never()).sendScoreChangeAlert(any(), any(), anyInt(), anyInt());
    }

    @Test
    void latestThrowsWhenNoScoreExists() {
        when(repository.findFirstByUserIdOrderByCalculatedAtDescIdDesc(99L)).thenReturn(Optional.empty());
        assertThrows(CreditScoreNotFoundException.class, () -> service.getLatest(99L));
    }
}
