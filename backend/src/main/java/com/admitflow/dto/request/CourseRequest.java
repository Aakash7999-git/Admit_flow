package com.admitflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating or updating a course within the authenticated institution.
 * Any supplied {@code institutionId} is never trusted for authorization and is rejected if mismatched.
 */
public record CourseRequest(
        UUID institutionId,

        @NotBlank(message = "Course name is required")
        @Size(max = 200, message = "Course name must not exceed 200 characters")
        String courseName,

        @NotBlank(message = "Course code is required")
        @Size(max = 50, message = "Course code must not exceed 50 characters")
        @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Course code may only contain letters, numbers, hyphens, and underscores")
        String courseCode,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description
) {
}
