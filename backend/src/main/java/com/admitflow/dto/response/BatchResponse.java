package com.admitflow.dto.response;

import com.admitflow.entity.Batch;
import com.admitflow.entity.EntityStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Response DTO for institution-scoped batch records.
 */
public record BatchResponse(
        UUID id,
        UUID institutionId,
        UUID courseId,
        String batchName,
        String academicYear,
        LocalDate startDate,
        LocalDate endDate,
        Integer intakeCapacity,
        EntityStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static BatchResponse from(Batch batch) {
        return new BatchResponse(
                batch.getId(),
                batch.getInstitution().getId(),
                batch.getCourse().getId(),
                batch.getBatchName(),
                batch.getAcademicYear(),
                batch.getStartDate(),
                batch.getEndDate(),
                batch.getIntakeCapacity(),
                batch.getStatus(),
                batch.getCreatedAt(),
                batch.getUpdatedAt()
        );
    }
}
