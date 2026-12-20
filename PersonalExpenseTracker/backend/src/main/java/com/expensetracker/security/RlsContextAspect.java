package com.expensetracker.security;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Propagates the verified JWT user UUID into PostgreSQL transaction-local settings
 * (request.jwt.claim.sub / request.jwt.claims) before @Transactional service methods run.
 * Ordered after @EnableTransactionManagement(order = 0) so set_config(..., true) runs
 * inside the active JDBC transaction.
 */
@Aspect
@Component
@Order(10)
public class RlsContextAspect {

    @PersistenceContext
    private EntityManager entityManager;

    @Before("@within(org.springframework.transaction.annotation.Transactional) || @annotation(org.springframework.transaction.annotation.Transactional)")
    public void applyRlsJwtClaims() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return;
        }
        String subject = jwt.getSubject();
        if (subject == null || subject.isBlank()) {
            return;
        }
        String claimsJson = "{\"sub\":\"" + subject + "\",\"role\":\"authenticated\"}";
        entityManager.createNativeQuery("SELECT set_config('request.jwt.claim.sub', :sub, true)")
                .setParameter("sub", subject)
                .getSingleResult();
        entityManager.createNativeQuery("SELECT set_config('request.jwt.claims', :claims, true)")
                .setParameter("claims", claimsJson)
                .getSingleResult();
    }
}
