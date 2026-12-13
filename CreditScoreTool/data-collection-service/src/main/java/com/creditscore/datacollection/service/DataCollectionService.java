package com.creditscore.datacollection.service;

import com.creditscore.common.crypto.AesEncryptor;
import com.creditscore.common.event.FinancialDataEvent;
import com.creditscore.common.exception.ExternalApiIntegrationException;
import com.creditscore.common.security.AuthUser;
import com.creditscore.datacollection.dto.SubmissionRequest;
import com.creditscore.datacollection.dto.SubmissionResponse;
import com.creditscore.datacollection.entity.FinancialRecord;
import com.creditscore.datacollection.mapper.ExternalDataMapper;
import com.creditscore.datacollection.repository.FinancialRecordRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DataCollectionService {

    private static final Logger log = LogManager.getLogger(DataCollectionService.class);

    private final Map<String, ExternalDataMapper> mappers;
    private final FinancialRecordRepository repository;
    private final KafkaTemplate<String, FinancialDataEvent> kafkaTemplate;
    private final AesEncryptor encryptor;
    private final ObjectMapper objectMapper;
    private final String topic;

    public DataCollectionService(List<ExternalDataMapper> mapperList, FinancialRecordRepository repository,
                                 KafkaTemplate<String, FinancialDataEvent> kafkaTemplate, AesEncryptor encryptor,
                                 ObjectMapper objectMapper,
                                 @Value("${app.kafka.topic:financial-data-events}") String topic) {
        this.mappers = mapperList.stream().collect(Collectors.toMap(ExternalDataMapper::source, Function.identity()));
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.encryptor = encryptor;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    public SubmissionResponse submit(SubmissionRequest request, AuthUser caller) {
        Long targetUser = request.getUserId() != null ? request.getUserId() : caller.getUserId();

        ExternalDataMapper mapper = mappers.get(request.getSource().toUpperCase());
        if (mapper == null) {
            throw new ExternalApiIntegrationException("Unknown data source '" + request.getSource()
                    + "'. Supported: " + mappers.keySet());
        }

        FinancialDataEvent event = mapper.map(request.getPayload());
        event.setUserId(targetUser);
        event.setSource(mapper.source());
        // The caller's email comes from their JWT, so we only know it when they submit for themselves.
        event.setEmailId(targetUser.equals(caller.getUserId()) ? caller.getEmail() : null);

        FinancialRecord record = new FinancialRecord();
        record.setUserId(targetUser);
        record.setSource(mapper.source());
        record.setEncryptedPayload(encryptor.encrypt(toJson(request)));
        record = repository.save(record);

        publish(event);
        log.info("Published financial data for user {} from {}", targetUser, mapper.source());
        return new SubmissionResponse(record.getId(), targetUser, mapper.source(), "PUBLISHED");
    }

    private String toJson(SubmissionRequest request) {
        try {
            return objectMapper.writeValueAsString(request.getPayload());
        } catch (JsonProcessingException e) {
            throw new ExternalApiIntegrationException("Payload is not valid JSON", e);
        }
    }

    private void publish(FinancialDataEvent event) {
        try {
            kafkaTemplate.send(topic, String.valueOf(event.getUserId()), event).get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new IllegalStateException("Could not publish to Kafka. Is the broker running?", e);
        }
    }
}
