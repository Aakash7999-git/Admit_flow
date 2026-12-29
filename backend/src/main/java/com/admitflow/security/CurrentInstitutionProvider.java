package com.admitflow.security;

import com.admitflow.exception.InstitutionAccessDeniedException;
import com.admitflow.exception.UnauthorizedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Resolves the authenticated user's institution strictly from Spring Security's
 * trusted {@link SecurityContextHolder}. Never reads tenant identity from request bodies or headers.
 */
@Component
public class CurrentInstitutionProvider {

    /**
     * Returns the current authenticated {@link InstitutionContext}.
     *
     * @throws UnauthorizedException if no authenticated {@link InstitutionPrincipal} is present
     */
    public InstitutionContext getCurrentContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken
                || !(authentication.getPrincipal() instanceof InstitutionPrincipal principal)) {
            throw new UnauthorizedException("Authentication is required to access this resource");
        }

        if (!principal.isEnabled()) {
            throw new InstitutionAccessDeniedException("Authenticated account is inactive");
        }

        return new InstitutionContext(
                principal.getUserId(),
                principal.getUsername(),
                principal.getInstitutionId(),
                principal.getRoleCodes(),
                principal.isPlatformAdmin()
        );
    }

    /**
     * Returns the authenticated user's institution ID.
     *
     * @throws UnauthorizedException if unauthenticated
     * @throws InstitutionAccessDeniedException if the authenticated principal has no institution scope
     */
    public UUID getCurrentInstitutionId() {
        InstitutionContext context = getCurrentContext();
        if (context.institutionId() == null) {
            throw new InstitutionAccessDeniedException("An institution-scoped principal is required");
        }
        return context.institutionId();
    }
}
