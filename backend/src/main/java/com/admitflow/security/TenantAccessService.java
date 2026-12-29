package com.admitflow.security;

import com.admitflow.entity.EntityStatus;
import com.admitflow.entity.Institution;
import com.admitflow.entity.StaffRole;
import com.admitflow.exception.InstitutionAccessDeniedException;
import com.admitflow.exception.ResourceNotFoundException;
import com.admitflow.repository.InstitutionRepository;
import com.admitflow.repository.StaffRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.UUID;

/**
 * Central policy enforcement point for multi-tenant isolation, active institution status,
 * active role status, and role-based authorization checks.
 */
@Service
public class TenantAccessService {

    private static final Logger auditLog = LoggerFactory.getLogger("AUDIT");

    private final CurrentInstitutionProvider currentInstitutionProvider;
    private final InstitutionRepository institutionRepository;
    private final StaffRoleRepository staffRoleRepository;

    public TenantAccessService(
            CurrentInstitutionProvider currentInstitutionProvider,
            InstitutionRepository institutionRepository,
            StaffRoleRepository staffRoleRepository
    ) {
        this.currentInstitutionProvider = currentInstitutionProvider;
        this.institutionRepository = institutionRepository;
        this.staffRoleRepository = staffRoleRepository;
    }

    public InstitutionContext requireAuthenticatedContext() {
        return currentInstitutionProvider.getCurrentContext();
    }

    /**
     * Ensures the caller is a platform administrator.
     */
    public InstitutionContext requirePlatformAdmin() {
        InstitutionContext context = currentInstitutionProvider.getCurrentContext();
        if (!context.platformAdmin()) {
            auditDenied(context, "PLATFORM_ADMIN_REQUIRED", "institution", null);
            throw new InstitutionAccessDeniedException("Platform administrator privileges are required");
        }
        return context;
    }

    /**
     * Ensures the caller belongs to an active institution and returns that {@link Institution}.
     * Also enforces that if the client supplied an optional {@code requestedInstitutionId},
     * it matches the authenticated user's own institution.
     */
    public Institution requireActiveInstitution(UUID requestedInstitutionId) {
        InstitutionContext context = currentInstitutionProvider.getCurrentContext();
        if (context.institutionId() == null) {
            throw new InstitutionAccessDeniedException("An institution-scoped principal is required");
        }

        verifyNoInstitutionSpoofing(context, requestedInstitutionId);

        Institution institution = institutionRepository.findById(context.institutionId())
                .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));

        if (institution.getStatus() != EntityStatus.ACTIVE) {
            auditDenied(context, "INACTIVE_INSTITUTION_ACCESS", "institution", institution.getId());
            throw new InstitutionAccessDeniedException("Institution is inactive");
        }

        ensureAssignedRolesNotAllDeactivated(context);
        return institution;
    }

    /**
     * Verifies the caller has an active institution AND holds at least one of the allowed roles.
     */
    public Institution requireActiveInstitutionWithAnyRole(UUID requestedInstitutionId, String... allowedRoles) {
        InstitutionContext context = currentInstitutionProvider.getCurrentContext();
        Institution institution = requireActiveInstitution(requestedInstitutionId);

        if (!context.hasAnyRole(allowedRoles)) {
            auditDenied(context, "ROLE_DENIED:" + Arrays.toString(allowedRoles), "institution", institution.getId());
            throw new InstitutionAccessDeniedException("You do not have permission to perform this action");
        }

        boolean hasActiveAllowedRole = context.roleCodes().stream()
                .filter(code -> Arrays.asList(allowedRoles).contains(code))
                .anyMatch(code -> isRoleActiveIfDefined(institution.getId(), code));

        if (!hasActiveAllowedRole) {
            auditDenied(context, "INACTIVE_ROLE_DENIED", "staff_role", null);
            throw new InstitutionAccessDeniedException("Assigned role is inactive");
        }

        return institution;
    }

    /**
     * Rejects any request payload that attempts to pass an institution ID different from
     * the authenticated user's trusted security context.
     */
    public void verifyNoInstitutionSpoofing(InstitutionContext context, UUID requestedInstitutionId) {
        if (requestedInstitutionId != null && !requestedInstitutionId.equals(context.institutionId())) {
            auditDenied(context, "INSTITUTION_SPOOF_ATTEMPT", "institution", requestedInstitutionId);
            throw new InstitutionAccessDeniedException("Cross-institution requests are not permitted");
        }
    }

    /**
     * Logs a non-sensitive structured audit event for administrative actions.
     */
    public void auditAction(String action, String resourceType, UUID resourceId, UUID institutionId) {
        InstitutionContext context = currentInstitutionProvider.getCurrentContext();
        auditLog.info("actor={} institutionId={} action={} resourceType={} resourceId={}",
                context.username(), institutionId, action, resourceType, resourceId);
    }

    private void ensureAssignedRolesNotAllDeactivated(InstitutionContext context) {
        if (context.roleCodes().isEmpty()) {
            throw new InstitutionAccessDeniedException("No role assigned for institution access");
        }
        boolean anyActive = context.roleCodes().stream()
                .anyMatch(code -> isRoleActiveIfDefined(context.institutionId(), code));
        if (!anyActive) {
            auditDenied(context, "ALL_ROLES_INACTIVE", "staff_role", null);
            throw new InstitutionAccessDeniedException("Assigned role is inactive");
        }
    }

    /**
     * If the institution has a {@link StaffRole} definition for {@code roleCode},
     * honors its {@code is_active} flag. Built-in claim codes without a DB override remain usable.
     */
    private boolean isRoleActiveIfDefined(UUID institutionId, String roleCode) {
        return staffRoleRepository.findByInstitutionIdAndRoleCodeIgnoreCase(institutionId, roleCode)
                .map(StaffRole::isActive)
                .orElse(true);
    }

    private void auditDenied(InstitutionContext context, String reason, String resourceType, UUID resourceId) {
        auditLog.warn("DENIED actor={} institutionId={} reason={} resourceType={} resourceId={}",
                context.username(), context.institutionId(), reason, resourceType, resourceId);
    }
}
