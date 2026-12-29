package com.admitflow.service;

import com.admitflow.dto.request.BatchRequest;
import com.admitflow.dto.response.BatchResponse;
import com.admitflow.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BatchService {

    BatchResponse createBatch(BatchRequest request);

    BatchResponse getBatchById(UUID id);

    PageResponse<BatchResponse> listBatches(UUID courseId, Pageable pageable);

    BatchResponse updateBatch(UUID id, BatchRequest request);

    BatchResponse deactivateBatch(UUID id);
}
