package com.creditscore.common.security;

import com.creditscore.common.exception.UnauthorizedAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Role-based access helpers: customers see their own data, officers see everyone's. */
public final class AccessGuard {
    private AccessGuard() { }

    public static AuthUser current() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !(a.getPrincipal() instanceof AuthUser)) {
            throw new UnauthorizedAccessException("Not authenticated");
        }
        return (AuthUser) a.getPrincipal();
    }

    public static AuthUser requireSelfOrOfficer(Long userId) {
        AuthUser user = current();
        if (!user.isOfficer() && !user.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("You can only access your own data");
        }
        return user;
    }
}
