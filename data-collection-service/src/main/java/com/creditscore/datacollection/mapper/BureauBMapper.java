package com.creditscore.datacollection.mapper;

import com.creditscore.common.event.FinancialDataEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

/** Bureau B: nested camelCase JSON. */
@Component
public class BureauBMapper extends BaseMapper {
    @Override public String source() { return "BUREAU_B"; }

    @Override
    public FinancialDataEvent map(JsonNode p) {
        FinancialDataEvent e = new FinancialDataEvent();
        e.setMonthlyIncome(number(p, "income.monthly"));
        e.setTotalDebt(number(p, "liabilities.total"));
        e.setCreditLimit(number(p, "credit.limit"));
        e.setCreditUsed(number(p, "credit.balance"));
        e.setOnTimePayments(whole(p, "history.onTime"));
        e.setLatePayments(whole(p, "history.late"));
        e.setAccountAgeMonths(whole(p, "history.ageMonths"));
        e.setHardInquiries(whole(p, "history.inquiries"));
        return e;
    }
}
