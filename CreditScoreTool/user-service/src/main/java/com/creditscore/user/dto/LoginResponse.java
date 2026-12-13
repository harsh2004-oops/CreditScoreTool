package com.creditscore.user.dto;

import com.creditscore.common.serialization.PartialMaskingSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

public class LoginResponse {
    private final String token;
    private final String tokenType = "Bearer";
    private final Long userId;
    private final String username;
    private final String role;
    @JsonSerialize(using = PartialMaskingSerializer.class)
    private final String email;

    public LoginResponse(String token, Long userId, String username, String email, String role) {
        this.token = token; this.userId = userId; this.username = username; this.email = email; this.role = role;
    }
    public String getToken() { return token; }
    public String getTokenType() { return tokenType; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
}
