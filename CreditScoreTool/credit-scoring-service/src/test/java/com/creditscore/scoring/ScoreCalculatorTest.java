package com.creditscore.scoring;

import com.creditscore.common.event.FinancialDataEvent;
import com.creditscore.scoring.service.ScoreCalculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoreCalculatorTest {

    private final ScoreCalculator calculator = new ScoreCalculator();

    private FinancialDataEvent event(double income, double debt, double limit, double used, int onTime, int late, int ageMonths, int inquiries) {
        FinancialDataEvent e = new FinancialDataEvent();
        e.setMonthlyIncome(income); e.setTotalDebt(debt); e.setCreditLimit(limit); e.setCreditUsed(used);
        e.setOnTimePayments(onTime); e.setLatePayments(late); e.setAccountAgeMonths(ageMonths); e.setHardInquiries(inquiries);
        return e;
    }

    @Test
    void perfectProfileGivesMaximumScore() {
        assertEquals(850, calculator.calculate(event(8000, 0, 20000, 0, 100, 0, 240, 0)));
    }

    @Test
    void worstProfileIsNearMinimum() {
        int score = calculator.calculate(event(1000, 90000, 5000, 5000, 0, 20, 6, 12));
        assertTrue(score >= 300 && score < 320, "score was " + score);
    }

    @Test
    void lowerUtilisationImprovesScore() {
        int high = calculator.calculate(event(4000, 5000, 10000, 9000, 40, 2, 60, 1));
        int low = calculator.calculate(event(4000, 5000, 10000, 1000, 40, 2, 60, 1));
        assertTrue(low > high);
    }

    @Test
    void ratingBandsMatchScore() {
        assertEquals("EXCEPTIONAL", calculator.rating(820));
        assertEquals("GOOD", calculator.rating(700));
        assertEquals("FAIR", calculator.rating(600));
        assertEquals("POOR", calculator.rating(500));
    }
}
