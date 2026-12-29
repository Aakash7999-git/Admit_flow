package com.admitflow.service.impl;

import com.admitflow.dto.request.InstitutionRequest;
import com.admitflow.dto.response.InstitutionResponse;
import com.admitflow.dto.response.PageResponse;
import com.admitflow.entity.EntityStatus;
import com.admitflow.entity.Institution;
import com.admitflow.exception.DuplicateResourceException;
import com.admitflow.exception.InstitutionAccessDeniedException;
import com.admitflow.exception.ResourceNotFoundException;
import com.admitflow.repository.InstitutionRepository;
import com.admitflow.security.InstitutionContext;
import com.admitflow.security.RoleCode;
import com.admitflow.security.TenantAccessService;
import com.admitflow.service.InstitutionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class InstitutionServiceImpl implements InstitutionService {

    private final InstitutionRepository institutionRepository;
    private final TenantAccessService tenantAccessService;

    public InstitutionServiceImpl(
            InstitutionRepository institutionRepository,
            TenantAccessService tenantAccessService
    ) {
        this.institutionRepository = institutionRepository;
        this.tenantAccessService = tenantAccessService;
    }

    @Override
    @Transactional
    public InstitutionResponse createInstitution(InstitutionRequest request) {
        InstitutionContext context = tenantAccessService.requirePlatformAdmin();
        String normalizedCode = normalizeCode(request.institutionCode());

        if (institutionRepository.existsByInstitutionCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Institution code already exists");
        }

        Institution institution = new Institution();
        institution.setName(request.name().trim());
        institution.setInstitutionCode(normalizedCode);
        institution.setEmail(trimToNull(request.email()));
        institution.setPhone(trimToNull(request.phone()));
        institution.setAddress(trimToNull(request.address()));
        institution.setStatus(EntityStatus.ACTIVE);
        institution.setCreatedBy(context.username());
        institution.setUpdatedBy(context.username());

        Institution saved = institutionRepository.save(institution);
        tenantAccessService.auditAction("CREATE_INSTITUTION", "institution", saved.getId(), saved.getId());
        return InstitutionResponse.from(saved);
    }

    @Override
    public InstitutionResponse getCurrentInstitution() {
        Institution institution = tenantAccessService.requireActiveInstitution(null);
        return InstitutionResponse.from(institution);
    }

    @Override
    public InstitutionResponse getInstitutionById(UUID id) {
        InstitutionContext context = tenantAccessService.requireAuthenticatedContext();
        if (context.platformAdmin()) {
            Institution institution = institutionRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
            return InstitutionResponse.from(institution);
        }

        // Cross-tenant access always returns 404 to prevent leaking institution existence.
        if (!id.equals(context.institutionId())) {
            throw new ResourceNotFoundException("Institution not found");
        }

        Institution institution = tenantAccessService.requireActiveInstitution(null);
        return InstitutionResponse.from(institution);
    }

    @Override
    public PageResponse<InstitutionResponse> listInstitutions(Pageable pageable) {
        tenantAccessService.requirePlatformAdmin();
        Page<InstitutionResponse> page = institutionRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(InstitutionResponse::from);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public InstitutionResponse updateInstitution(UUID id, InstitutionRequest request) {
        InstitutionContext context = tenantAccessService.requireAuthenticatedContext();
        Institution institution;

        if (context.platformAdmin()) {
            institution = institutionRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
        } else {
            if (!id.equals(context.institutionId())) {
                throw new ResourceNotFoundException("Institution not found");
            }
            if (!context.hasRole(RoleCode.INSTITUTION_ADMIN)) {
                throw new InstitutionAccessDeniedException("Only institution administrators can update institution details");
            }
            institution = tenantAccessService.requireActiveInstitutionWithAnyRole(null, RoleCode.INSTITUTION_ADMIN);
        }

        String normalizedCode = normalizeCode(request.institutionCode());
        if (institutionRepository.existsByInstitutionCodeIgnoreCaseAndIdNot(normalizedCode, institution.getId())) {
            throw new DuplicateResourceException("Institution code already exists");
        }

        institution.setName(request.name().trim());
        institution.setInstitutionCode(normalizedCode);
        institution.setEmail(trimToNull(request.email()));
        institution.setPhone(trimToNull(request.phone()));
        institution.setAddress(trimToNull(request.address()));
        institution.setUpdatedBy(context.username());

        Institution updated = institutionRepository.save(institution);
        tenantAccessService.auditAction("UPDATE_INSTITUTION", "institution", updated.getId(), updated.getId());
        return InstitutionResponse.from(updated);
    }

    @Override
    @Transactional
    public InstitutionResponse deactivateInstitution(UUID id) {
        InstitutionContext context = tenantAccessService.requirePlatformAdmin();
        Institution institution = institutionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));

        institution.setStatus(EntityStatus.INACTIVE);
        institution.setUpdatedBy(context.username());
        Institution updated = institutionRepository.save(institution);
        tenantAccessService.auditAction("DEACTIVATE_INSTITUTION", "institution", updated.getId(), updated.getId());
        return InstitutionResponse.from(updated);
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
