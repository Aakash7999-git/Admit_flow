package com.admitflow.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating or updating an institution.
 */
public record InstitutionRequest(
        @NotBlank(message = "Institution name is required")
        @Size(max = 200, message = "Institution name must not exceed 200 characters")
        String name,

        @NotBlank(message = "Institution code is required")
        @Size(max = 50, message = "Institution code must not exceed 50 characters")
        @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Institution code may only contain letters, numbers, hyphens, and underscores")
        String institutionCode,

        @Email(message = "Email must be a valid email address")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Size(max = 30, message = "Phone must not exceed 30 characters")
        String phone,

        @Size(max = 2000, message = "Address must not exceed 2000 characters")
        String address
) {
}
