package com.admitflow.service.impl;

import com.admitflow.dto.request.StaffRoleRequest;
import com.admitflow.dto.response.PageResponse;
import com.admitflow.dto.response.StaffRoleResponse;
import com.admitflow.entity.Institution;
import com.admitflow.entity.StaffRole;
import com.admitflow.exception.DuplicateResourceException;
import com.admitflow.exception.ResourceNotFoundException;
import com.admitflow.repository.StaffRoleRepository;
import com.admitflow.security.RoleCode;
import com.admitflow.security.TenantAccessService;
import com.admitflow.service.StaffRoleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class StaffRoleServiceImpl implements StaffRoleService {

    private final StaffRoleRepository staffRoleRepository;
    private final TenantAccessService tenantAccessService;

    public StaffRoleServiceImpl(
            StaffRoleRepository staffRoleRepository,
            TenantAccessService tenantAccessService
    ) {
        this.staffRoleRepository = staffRoleRepository;
        this.tenantAccessService = tenantAccessService;
    }

    @Override
    @Transactional
    public StaffRoleResponse createRole(StaffRoleRequest request) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(
                request.institutionId(), RoleCode.INSTITUTION_ADMIN);
        String normalizedCode = normalizeCode(request.roleCode());

        if (staffRoleRepository.existsByInstitutionIdAndRoleCodeIgnoreCase(institution.getId(), normalizedCode)) {
            throw new DuplicateResourceException("Role code already exists in this institution");
        }

        StaffRole role = new StaffRole();
        role.setInstitution(institution);
        role.setRoleName(request.roleName().trim());
        role.setRoleCode(normalizedCode);
        role.setDescription(trimToNull(request.description()));
        role.setActive(true);

        StaffRole saved = staffRoleRepository.save(role);
        tenantAccessService.auditAction("CREATE_STAFF_ROLE", "staff_role", saved.getId(), institution.getId());
        return StaffRoleResponse.from(saved);
    }

    @Override
    public StaffRoleResponse getRoleById(UUID id) {
        Institution institution = tenantAccessService.requireActiveInstitution(null);
        StaffRole role = staffRoleRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff role not found"));
        return StaffRoleResponse.from(role);
    }

    @Override
    public PageResponse<StaffRoleResponse> listRoles(Pageable pageable) {
        Institution institution = tenantAccessService.requireActiveInstitution(null);
        Page<StaffRoleResponse> page = staffRoleRepository.findAllByInstitutionId(institution.getId(), pageable)
                .map(StaffRoleResponse::from);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public StaffRoleResponse updateRole(UUID id, StaffRoleRequest request) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(
                request.institutionId(), RoleCode.INSTITUTION_ADMIN);
        StaffRole role = staffRoleRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff role not found"));

        String normalizedCode = normalizeCode(request.roleCode());
        if (staffRoleRepository.existsByInstitutionIdAndRoleCodeIgnoreCaseAndIdNot(
                institution.getId(), normalizedCode, role.getId())) {
            throw new DuplicateResourceException("Role code already exists in this institution");
        }

        role.setRoleName(request.roleName().trim());
        role.setRoleCode(normalizedCode);
        role.setDescription(trimToNull(request.description()));

        StaffRole updated = staffRoleRepository.save(role);
        tenantAccessService.auditAction("UPDATE_STAFF_ROLE", "staff_role", updated.getId(), institution.getId());
        return StaffRoleResponse.from(updated);
    }

    @Override
    @Transactional
    public StaffRoleResponse deactivateRole(UUID id) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(
                null, RoleCode.INSTITUTION_ADMIN);
        StaffRole role = staffRoleRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff role not found"));

        role.setActive(false);
        StaffRole updated = staffRoleRepository.save(role);
        tenantAccessService.auditAction("DEACTIVATE_STAFF_ROLE", "staff_role", updated.getId(), institution.getId());
        return StaffRoleResponse.from(updated);
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
