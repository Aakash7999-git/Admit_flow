package com.admitflow.controller;

import com.admitflow.dto.request.StaffRoleRequest;
import com.admitflow.dto.response.ApiResponse;
import com.admitflow.dto.response.PageResponse;
import com.admitflow.dto.response.StaffRoleResponse;
import com.admitflow.service.StaffRoleService;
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
@RequestMapping("/api/staff-roles")
public class StaffRoleController {

    private final StaffRoleService staffRoleService;

    public StaffRoleController(StaffRoleService staffRoleService) {
        this.staffRoleService = staffRoleService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StaffRoleResponse>> create(@Valid @RequestBody StaffRoleRequest request) {
        StaffRoleResponse created = staffRoleService.createRole(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Staff role created successfully", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StaffRoleResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Staff role retrieved", staffRoleService.getRoleById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<StaffRoleResponse>>> list(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Staff roles retrieved", staffRoleService.listRoles(pageable)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StaffRoleResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody StaffRoleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Staff role updated successfully",
                staffRoleService.updateRole(id, request)));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<StaffRoleResponse>> deactivate(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Staff role deactivated successfully",
                staffRoleService.deactivateRole(id)));
    }
}
