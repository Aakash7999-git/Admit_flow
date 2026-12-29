package com.admitflow.controller;

import com.admitflow.dto.request.BatchRequest;
import com.admitflow.dto.response.ApiResponse;
import com.admitflow.dto.response.BatchResponse;
import com.admitflow.dto.response.PageResponse;
import com.admitflow.service.BatchService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/batches")
public class BatchController {

    private final BatchService batchService;

    public BatchController(BatchService batchService) {
        this.batchService = batchService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BatchResponse>> create(@Valid @RequestBody BatchRequest request) {
        BatchResponse created = batchService.createBatch(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Batch created successfully", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BatchResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Batch retrieved", batchService.getBatchById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BatchResponse>>> list(
            @RequestParam(required = false) UUID courseId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Batches retrieved", batchService.listBatches(courseId, pageable)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BatchResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody BatchRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Batch updated successfully",
                batchService.updateBatch(id, request)));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<BatchResponse>> deactivate(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Batch deactivated successfully",
                batchService.deactivateBatch(id)));
    }
}
