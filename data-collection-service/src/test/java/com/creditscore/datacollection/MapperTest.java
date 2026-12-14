package com.creditscore.datacollection;

import com.creditscore.common.event.FinancialDataEvent;
import com.creditscore.common.exception.ExternalApiIntegrationException;
import com.creditscore.datacollection.mapper.BureauAMapper;
import com.creditscore.datacollection.mapper.BureauBMapper;
import com.creditscore.datacollection.mapper.ManualEntryMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapperTest {

    private final ObjectMapper json = new ObjectMapper();

    @Test
    void bureauAIsConvertedToMonthlyAndMonths() throws Exception {
        String payload = "{\"annual_income\":60000,\"debt_total\":10000,\"credit_limit\":20000,\"credit_used\":4000,"
                + "\"payments_on_time\":50,\"payments_late\":2,\"account_age_years\":5,\"inquiries\":1}";
        FinancialDataEvent e = new BureauAMapper().map(json.readTree(payload));
        assertEquals(5000.0, e.getMonthlyIncome(), 0.001);
        assertEquals(60, e.getAccountAgeMonths());
        assertEquals(50, e.getOnTimePayments());
    }

    @Test
    void bureauBReadsNestedFields() throws Exception {
        String payload = "{\"income\":{\"monthly\":4000},\"liabilities\":{\"total\":8000},\"credit\":{\"limit\":10000,\"balance\":2500},"
                + "\"history\":{\"onTime\":30,\"late\":1,\"ageMonths\":48,\"inquiries\":2}}";
        FinancialDataEvent e = new BureauBMapper().map(json.readTree(payload));
        assertEquals(4000.0, e.getMonthlyIncome(), 0.001);
        assertEquals(2500.0, e.getCreditUsed(), 0.001);
        assertEquals(48, e.getAccountAgeMonths());
    }

    @Test
    void missingFieldIsRejected() throws Exception {
        assertThrows(ExternalApiIntegrationException.class,
                () -> new ManualEntryMapper().map(json.readTree("{\"monthlyIncome\":1000}")));
    }

    @Test
    void negativeValueIsRejected() throws Exception {
        String payload = "{\"monthlyIncome\":-5,\"totalDebt\":0,\"creditLimit\":0,\"creditUsed\":0,"
                + "\"onTimePayments\":0,\"latePayments\":0,\"accountAgeMonths\":0,\"hardInquiries\":0}";
        assertThrows(ExternalApiIntegrationException.class, () -> new ManualEntryMapper().map(json.readTree(payload)));
    }
}
