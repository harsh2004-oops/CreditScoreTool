package com.creditscore.datacollection.dto;

import com.fasterxml.jackson.databind.JsonNode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class SubmissionRequest {
    /** MANUAL, BUREAU_A or BUREAU_B - decides which mapper normalises the payload. */
    @NotBlank private String source;
    /** Optional. Customers can only submit for themselves; officers can submit for a customer. */
    private Long userId;
    @NotNull private JsonNode payload;

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public JsonNode getPayload() { return payload; }
    public void setPayload(JsonNode payload) { this.payload = payload; }
}
