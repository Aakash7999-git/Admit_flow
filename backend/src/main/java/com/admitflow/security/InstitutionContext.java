package com.admitflow.security;

import java.util.Set;
import java.util.UUID;

/**
 * Immutable snapshot of the authenticated actor and tenant scope for the current request.
 */
public record InstitutionContext(
        UUID userId,
        String username,
        UUID institutionId,
        Set<String> roleCodes,
        boolean platformAdmin
) {

    public boolean hasRole(String roleCode) {
        return roleCode != null && roleCodes.contains(roleCode.toUpperCase());
    }

    public boolean hasAnyRole(String... expectedRoles) {
        for (String role : expectedRoles) {
            if (hasRole(role)) {
                return true;
            }
        }
        return false;
    }
}
