package com.creditscore.scoring.service;

import com.creditscore.common.event.FinancialDataEvent;
import org.springframework.stereotype.Component;

/**
 * Weighted, FICO-style model producing a score between 300 and 850.
 * Weights: payment history 35%, credit utilisation 30%, account age 15%, debt-to-income 10%, hard inquiries 10%.
 */
@Component
public class ScoreCalculator {

    public static final int MIN = 300;
    public static final int MAX = 850;

    public int calculate(FinancialDataEvent e) {
        double payments = e.getOnTimePayments() + e.getLatePayments();
        double paymentFactor = payments == 0 ? 0.5 : e.getOnTimePayments() / payments;

        double utilisation = e.getCreditLimit() <= 0 ? 1.0 : Math.min(e.getCreditUsed() / e.getCreditLimit(), 1.0);
        double utilisationFactor = 1.0 - utilisation;

        double ageFactor = Math.min(e.getAccountAgeMonths() / 120.0, 1.0);

        double annualIncome = e.getMonthlyIncome() * 12;
        double debtToIncome = annualIncome <= 0 ? 1.0 : Math.min(e.getTotalDebt() / annualIncome, 1.0);
        double debtFactor = 1.0 - debtToIncome;

        double inquiryFactor = 1.0 - Math.min(e.getHardInquiries() / 10.0, 1.0);

        double weighted = 0.35 * paymentFactor + 0.30 * utilisationFactor + 0.15 * ageFactor
                + 0.10 * debtFactor + 0.10 * inquiryFactor;
        return (int) Math.round(MIN + (MAX - MIN) * weighted);
    }

    public String rating(int score) {
        if (score >= 800) return "EXCEPTIONAL";
        if (score >= 740) return "VERY_GOOD";
        if (score >= 670) return "GOOD";
        if (score >= 580) return "FAIR";
        return "POOR";
    }
}
