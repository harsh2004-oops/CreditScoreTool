package com.creditscore.datacollection.mapper;

import com.creditscore.common.event.FinancialDataEvent;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

/** Bureau A: flat snake_case JSON, annual income, account age in years. */
@Component
public class BureauAMapper extends BaseMapper {
    @Override public String source() { return "BUREAU_A"; }

    @Override
    public FinancialDataEvent map(JsonNode p) {
        FinancialDataEvent e = new FinancialDataEvent();
        e.setMonthlyIncome(number(p, "annual_income") / 12.0);
        e.setTotalDebt(number(p, "debt_total"));
        e.setCreditLimit(number(p, "credit_limit"));
        e.setCreditUsed(number(p, "credit_used"));
        e.setOnTimePayments(whole(p, "payments_on_time"));
        e.setLatePayments(whole(p, "payments_late"));
        e.setAccountAgeMonths((int) Math.round(number(p, "account_age_years") * 12));
        e.setHardInquiries(whole(p, "inquiries"));
        return e;
    }
}
