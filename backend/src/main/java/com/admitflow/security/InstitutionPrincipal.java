package com.admitflow.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Trusted authenticated principal carrying server-verified tenant and role claims.
 *
 * <p>Integration point for JWT / SSO authentication: the future authentication filter
 * validates the token, verifies active membership, builds this principal, and stores it
 * inside {@link org.springframework.security.core.context.SecurityContextHolder}.</p>
 */
public class InstitutionPrincipal implements UserDetails {

    private final UUID userId;
    private final String username;
    private final UUID institutionId;
    private final Set<String> roleCodes;
    private final boolean active;
    private final boolean platformAdmin;

    public InstitutionPrincipal(
            UUID userId,
            String username,
            UUID institutionId,
            Set<String> roleCodes,
            boolean active
    ) {
        this.userId = Objects.requireNonNull(userId, "userId is required");
        this.username = Objects.requireNonNull(username, "username is required");
        this.roleCodes = roleCodes == null
                ? Set.of()
                : Collections.unmodifiableSet(roleCodes.stream()
                        .filter(Objects::nonNull)
                        .map(String::trim)
                        .map(String::toUpperCase)
                        .collect(Collectors.toSet()));
        this.platformAdmin = this.roleCodes.contains(RoleCode.PLATFORM_ADMIN);
        if (!this.platformAdmin && institutionId == null) {
            throw new IllegalArgumentException("Non-platform principal must be scoped to an institutionId");
        }
        this.institutionId = institutionId;
        this.active = active;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getInstitutionId() {
        return institutionId;
    }

    public Set<String> getRoleCodes() {
        return roleCodes;
    }

    public boolean isPlatformAdmin() {
        return platformAdmin;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roleCodes.stream()
                .map(code -> new SimpleGrantedAuthority("ROLE_" + code))
                .toList();
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
