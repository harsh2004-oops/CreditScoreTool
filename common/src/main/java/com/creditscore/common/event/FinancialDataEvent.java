package com.creditscore.common.event;

/** Normalised financial data published by the Data Collection Service and consumed by the Credit Scoring Service. */
public class FinancialDataEvent {
    private Long userId;
    private String emailId;
    private String source;
    private double monthlyIncome;
    private double totalDebt;
    private double creditLimit;
    private double creditUsed;
    private int onTimePayments;
    private int latePayments;
    private int accountAgeMonths;
    private int hardInquiries;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmailId() { return emailId; }
    public void setEmailId(String emailId) { this.emailId = emailId; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public double getMonthlyIncome() { return monthlyIncome; }
    public void setMonthlyIncome(double monthlyIncome) { this.monthlyIncome = monthlyIncome; }
    public double getTotalDebt() { return totalDebt; }
    public void setTotalDebt(double totalDebt) { this.totalDebt = totalDebt; }
    public double getCreditLimit() { return creditLimit; }
    public void setCreditLimit(double creditLimit) { this.creditLimit = creditLimit; }
    public double getCreditUsed() { return creditUsed; }
    public void setCreditUsed(double creditUsed) { this.creditUsed = creditUsed; }
    public int getOnTimePayments() { return onTimePayments; }
    public void setOnTimePayments(int onTimePayments) { this.onTimePayments = onTimePayments; }
    public int getLatePayments() { return latePayments; }
    public void setLatePayments(int latePayments) { this.latePayments = latePayments; }
    public int getAccountAgeMonths() { return accountAgeMonths; }
    public void setAccountAgeMonths(int accountAgeMonths) { this.accountAgeMonths = accountAgeMonths; }
    public int getHardInquiries() { return hardInquiries; }
    public void setHardInquiries(int hardInquiries) { this.hardInquiries = hardInquiries; }
}
