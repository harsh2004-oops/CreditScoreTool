package com.creditscore.user.dto;

import com.creditscore.common.serialization.PartialMaskingSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

public class UserDTO {
    private final Long id;
    private final String username;
    private final String role;
    @JsonSerialize(using = PartialMaskingSerializer.class)   // GDPR: never expose the full email in API responses
    private final String email;

    public UserDTO(Long id, String username, String email, String role) {
        this.id = id; this.username = username; this.email = email; this.role = role;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
}
