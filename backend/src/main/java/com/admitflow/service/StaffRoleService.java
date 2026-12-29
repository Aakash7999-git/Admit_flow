package com.admitflow.service;

import com.admitflow.dto.request.StaffRoleRequest;
import com.admitflow.dto.response.PageResponse;
import com.admitflow.dto.response.StaffRoleResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface StaffRoleService {

    StaffRoleResponse createRole(StaffRoleRequest request);

    StaffRoleResponse getRoleById(UUID id);

    PageResponse<StaffRoleResponse> listRoles(Pageable pageable);

    StaffRoleResponse updateRole(UUID id, StaffRoleRequest request);

    StaffRoleResponse deactivateRole(UUID id);
}
