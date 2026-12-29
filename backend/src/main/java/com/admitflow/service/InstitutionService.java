package com.admitflow.service;

import com.admitflow.dto.request.InstitutionRequest;
import com.admitflow.dto.response.InstitutionResponse;
import com.admitflow.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface InstitutionService {

    InstitutionResponse createInstitution(InstitutionRequest request);

    InstitutionResponse getCurrentInstitution();

    InstitutionResponse getInstitutionById(UUID id);

    PageResponse<InstitutionResponse> listInstitutions(Pageable pageable);

    InstitutionResponse updateInstitution(UUID id, InstitutionRequest request);

    InstitutionResponse deactivateInstitution(UUID id);
}
