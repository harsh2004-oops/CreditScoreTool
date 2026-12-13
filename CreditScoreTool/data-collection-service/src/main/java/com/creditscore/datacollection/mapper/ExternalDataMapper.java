package com.creditscore.datacollection.mapper;

import com.creditscore.common.event.FinancialDataEvent;
import com.fasterxml.jackson.databind.JsonNode;

/** Strategy: one implementation per external data source. */
public interface ExternalDataMapper {
    String source();
    FinancialDataEvent map(JsonNode payload);
}
