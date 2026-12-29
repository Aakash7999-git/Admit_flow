package com.admitflow.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating or updating a batch within the authenticated institution.
 * Any supplied {@code institutionId} is never trusted for authorization and is rejected if mismatched.
 */
public record BatchRequest(
        UUID institutionId,

        @NotNull(message = "Course ID is required")
        UUID courseId,

        @NotBlank(message = "Batch name is required")
        @Size(max = 150, message = "Batch name must not exceed 150 characters")
        String batchName,

        @NotBlank(message = "Academic year is required")
        @Size(max = 20, message = "Academic year must not exceed 20 characters")
        String academicYear,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        @NotNull(message = "Intake capacity is required")
        @Min(value = 1, message = "Intake capacity must be at least 1")
        Integer intakeCapacity
) {
}
