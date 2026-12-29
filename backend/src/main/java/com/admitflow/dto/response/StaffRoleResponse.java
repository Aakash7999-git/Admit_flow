package com.admitflow.dto.response;

import com.admitflow.entity.StaffRole;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for institution-scoped staff role definitions.
 */
public record StaffRoleResponse(
        UUID id,
        UUID institutionId,
        String roleName,
        String roleCode,
        String description,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static StaffRoleResponse from(StaffRole role) {
        return new StaffRoleResponse(
                role.getId(),
                role.getInstitution().getId(),
                role.getRoleName(),
                role.getRoleCode(),
                role.getDescription(),
                role.isActive(),
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }
}
