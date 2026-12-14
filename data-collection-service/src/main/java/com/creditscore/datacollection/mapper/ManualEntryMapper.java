package com.creditscore.datacollection.mapper;

import com.creditscore.common.event.FinancialDataEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

/** Data typed in through our own UI form (already in our field names). */
@Component
public class ManualEntryMapper extends BaseMapper {
    @Override public String source() { return "MANUAL"; }

    @Override
    public FinancialDataEvent map(JsonNode p) {
        FinancialDataEvent e = new FinancialDataEvent();
        e.setMonthlyIncome(number(p, "monthlyIncome"));
        e.setTotalDebt(number(p, "totalDebt"));
        e.setCreditLimit(number(p, "creditLimit"));
        e.setCreditUsed(number(p, "creditUsed"));
        e.setOnTimePayments(whole(p, "onTimePayments"));
        e.setLatePayments(whole(p, "latePayments"));
        e.setAccountAgeMonths(whole(p, "accountAgeMonths"));
        e.setHardInquiries(whole(p, "hardInquiries"));
        return e;
    }
}
