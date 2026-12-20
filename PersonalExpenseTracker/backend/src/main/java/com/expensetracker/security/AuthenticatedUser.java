package com.expensetracker.security;

import com.expensetracker.exception.UnauthorizedAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Extracts the authenticated user identity strictly from the verified Supabase JWT.
 */
@Component
public class AuthenticatedUser {

    public UUID getUserId() {
        Jwt jwt = getJwt();
        String subject = jwt.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new UnauthorizedAccessException("Authenticated token is missing subject claim.");
        }
        try {
            return UUID.fromString(subject);
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedAccessException("Invalid user identifier in token.");
        }
    }

    public String getEmail() {
        return getJwt().getClaimAsString("email");
    }

    private Jwt getJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new UnauthorizedAccessException("Authentication is required.");
        }
        return jwt;
    }
}
