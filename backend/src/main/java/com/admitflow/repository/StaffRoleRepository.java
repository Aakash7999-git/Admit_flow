package com.admitflow.repository;

import com.admitflow.entity.StaffRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Tenant-aware repository for {@link StaffRole}.
 * Application-facing operations must always pass the authenticated {@code institutionId}.
 */
public interface StaffRoleRepository extends JpaRepository<StaffRole, UUID> {

    Optional<StaffRole> findByIdAndInstitutionId(UUID id, UUID institutionId);

    Optional<StaffRole> findByInstitutionIdAndRoleCodeIgnoreCase(UUID institutionId, String roleCode);

    Page<StaffRole> findAllByInstitutionId(UUID institutionId, Pageable pageable);

    boolean existsByInstitutionIdAndRoleCodeIgnoreCase(UUID institutionId, String roleCode);

    boolean existsByInstitutionIdAndRoleCodeIgnoreCaseAndIdNot(UUID institutionId, String roleCode, UUID id);
}
