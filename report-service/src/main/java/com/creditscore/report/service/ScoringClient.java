package com.creditscore.report.service;

import com.creditscore.common.dto.ScoreDTO;
import com.creditscore.common.exception.ExternalApiIntegrationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** REST client for the Credit Scoring Service. The caller's token is relayed so the same access rules apply. */
@Component
public class ScoringClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ScoringClient(RestTemplate restTemplate, @Value("${app.services.scoring-url:http://localhost:8082}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<ScoreDTO> fetchHistory(Long userId, String authorizationHeader) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorizationHeader);
        try {
            ResponseEntity<ScoreDTO[]> response = restTemplate.exchange(
                    baseUrl + "/scores/" + userId + "/history", HttpMethod.GET, new HttpEntity<>(headers), ScoreDTO[].class);
            return response.getBody() == null ? Collections.<ScoreDTO>emptyList() : Arrays.asList(response.getBody());
        } catch (RestClientException e) {
            throw new ExternalApiIntegrationException("Could not load score history: " + e.getMessage(), e);
        }
    }
}
