package com.creditscore.scoring.messaging;

import com.creditscore.common.event.FinancialDataEvent;
import com.creditscore.scoring.service.CreditScoringService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Real-time scoring: every new financial-data event triggers a recalculation. */
@Component
public class FinancialDataListener {

    private static final Logger log = LogManager.getLogger(FinancialDataListener.class);

    private final CreditScoringService scoringService;

    public FinancialDataListener(CreditScoringService scoringService) { this.scoringService = scoringService; }

    @KafkaListener(topics = "${app.kafka.topic:financial-data-events}", groupId = "credit-scoring-group")
    public void onFinancialData(FinancialDataEvent event) {
        if (event == null || event.getUserId() == null) {
            log.warn("Ignoring invalid financial data event");
            return;
        }
        scoringService.processFinancialData(event);
    }
}
