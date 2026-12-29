package com.admitflow.dto.response;

import com.admitflow.entity.EntityStatus;
import com.admitflow.entity.Institution;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for institution records.
 */
public record InstitutionResponse(
        UUID id,
        String name,
        String institutionCode,
        String email,
        String phone,
        String address,
        EntityStatus status,
        Instant createdAt,
        Instant updatedAt,
        String createdBy,
        String updatedBy
) {
    public static InstitutionResponse from(Institution institution) {
        return new InstitutionResponse(
                institution.getId(),
                institution.getName(),
                institution.getInstitutionCode(),
                institution.getEmail(),
                institution.getPhone(),
                institution.getAddress(),
                institution.getStatus(),
                institution.getCreatedAt(),
                institution.getUpdatedAt(),
                institution.getCreatedBy(),
                institution.getUpdatedBy()
        );
    }
}
