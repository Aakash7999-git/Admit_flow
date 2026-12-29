package com.admitflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating or updating an institution-scoped staff role definition.
 * Any supplied {@code institutionId} is never trusted for authorization and is rejected if mismatched.
 */
public record StaffRoleRequest(
        UUID institutionId,

        @NotBlank(message = "Role name is required")
        @Size(max = 100, message = "Role name must not exceed 100 characters")
        String roleName,

        @NotBlank(message = "Role code is required")
        @Size(max = 50, message = "Role code must not exceed 50 characters")
        @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "Role code may only contain letters, numbers, and underscores")
        String roleCode,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description
) {
}
