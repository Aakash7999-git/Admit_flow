package com.admitflow.controller;

import com.admitflow.dto.request.InstitutionRequest;
import com.admitflow.dto.response.ApiResponse;
import com.admitflow.dto.response.InstitutionResponse;
import com.admitflow.dto.response.PageResponse;
import com.admitflow.service.InstitutionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/institutions")
public class InstitutionController {

    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InstitutionResponse>> create(@Valid @RequestBody InstitutionRequest request) {
        InstitutionResponse created = institutionService.createInstitution(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Institution created successfully", created));
    }

    @GetMapping("/current")
    public ResponseEntity<ApiResponse<InstitutionResponse>> getCurrent() {
        return ResponseEntity.ok(ApiResponse.success("Institution retrieved", institutionService.getCurrentInstitution()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InstitutionResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Institution retrieved", institutionService.getInstitutionById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<InstitutionResponse>>> list(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Institutions retrieved", institutionService.listInstitutions(pageable)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InstitutionResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody InstitutionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Institution updated successfully",
                institutionService.updateInstitution(id, request)));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<InstitutionResponse>> deactivate(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Institution deactivated successfully",
                institutionService.deactivateInstitution(id)));
    }
}
