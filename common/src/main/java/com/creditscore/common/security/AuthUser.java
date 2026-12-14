package com.creditscore.common.security;

/** The authenticated caller, rebuilt from the JWT on every request. */
public class AuthUser {
    public static final String CUSTOMER = "CUSTOMER";
    public static final String OFFICER = "OFFICER";

    private final Long userId;
    private final String username;
    private final String email;
    private final String role;

    public AuthUser(Long userId, String username, String email, String role) {
        this.userId = userId; this.username = username; this.email = email; this.role = role;
    }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public boolean isOfficer() { return OFFICER.equals(role); }
}
