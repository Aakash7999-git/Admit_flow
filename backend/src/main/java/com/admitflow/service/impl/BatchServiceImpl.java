package com.admitflow.service.impl;

import com.admitflow.dto.request.BatchRequest;
import com.admitflow.dto.response.BatchResponse;
import com.admitflow.dto.response.PageResponse;
import com.admitflow.entity.Batch;
import com.admitflow.entity.Course;
import com.admitflow.entity.EntityStatus;
import com.admitflow.entity.Institution;
import com.admitflow.exception.BadRequestException;
import com.admitflow.exception.DuplicateResourceException;
import com.admitflow.exception.ResourceNotFoundException;
import com.admitflow.repository.BatchRepository;
import com.admitflow.repository.CourseRepository;
import com.admitflow.security.RoleCode;
import com.admitflow.security.TenantAccessService;
import com.admitflow.service.BatchService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class BatchServiceImpl implements BatchService {

    private static final String[] WRITE_ROLES = {
            RoleCode.INSTITUTION_ADMIN,
            RoleCode.ADMISSION_MANAGER
    };

    private final BatchRepository batchRepository;
    private final CourseRepository courseRepository;
    private final TenantAccessService tenantAccessService;

    public BatchServiceImpl(
            BatchRepository batchRepository,
            CourseRepository courseRepository,
            TenantAccessService tenantAccessService
    ) {
        this.batchRepository = batchRepository;
        this.courseRepository = courseRepository;
        this.tenantAccessService = tenantAccessService;
    }

    @Override
    @Transactional
    public BatchResponse createBatch(BatchRequest request) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(
                request.institutionId(), WRITE_ROLES);
        validateDateRange(request);

        // Tenant-scoped lookup prevents linking a batch to another institution's course.
        Course course = courseRepository.findByIdAndInstitutionId(request.courseId(), institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        String batchName = request.batchName().trim();
        String academicYear = request.academicYear().trim();
        if (batchRepository.existsByInstitutionIdAndCourseIdAndBatchNameIgnoreCaseAndAcademicYear(
                institution.getId(), course.getId(), batchName, academicYear)) {
            throw new DuplicateResourceException("Batch already exists for this course and academic year");
        }

        Batch batch = new Batch();
        batch.setInstitution(institution);
        batch.setCourse(course);
        batch.setBatchName(batchName);
        batch.setAcademicYear(academicYear);
        batch.setStartDate(request.startDate());
        batch.setEndDate(request.endDate());
        batch.setIntakeCapacity(request.intakeCapacity());
        batch.setStatus(EntityStatus.ACTIVE);

        Batch saved = batchRepository.save(batch);
        tenantAccessService.auditAction("CREATE_BATCH", "batch", saved.getId(), institution.getId());
        return BatchResponse.from(saved);
    }

    @Override
    public BatchResponse getBatchById(UUID id) {
        Institution institution = tenantAccessService.requireActiveInstitution(null);
        Batch batch = batchRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
        return BatchResponse.from(batch);
    }

    @Override
    public PageResponse<BatchResponse> listBatches(UUID courseId, Pageable pageable) {
        Institution institution = tenantAccessService.requireActiveInstitution(null);
        Page<BatchResponse> page;
        if (courseId != null) {
            courseRepository.findByIdAndInstitutionId(courseId, institution.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
            page = batchRepository.findAllByInstitutionIdAndCourseId(institution.getId(), courseId, pageable)
                    .map(BatchResponse::from);
        } else {
            page = batchRepository.findAllByInstitutionId(institution.getId(), pageable)
                    .map(BatchResponse::from);
        }
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public BatchResponse updateBatch(UUID id, BatchRequest request) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(
                request.institutionId(), WRITE_ROLES);
        validateDateRange(request);

        Batch batch = batchRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
        Course course = courseRepository.findByIdAndInstitutionId(request.courseId(), institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        String batchName = request.batchName().trim();
        String academicYear = request.academicYear().trim();
        if (batchRepository.existsByInstitutionIdAndCourseIdAndBatchNameIgnoreCaseAndAcademicYearAndIdNot(
                institution.getId(), course.getId(), batchName, academicYear, batch.getId())) {
            throw new DuplicateResourceException("Batch already exists for this course and academic year");
        }

        batch.setCourse(course);
        batch.setBatchName(batchName);
        batch.setAcademicYear(academicYear);
        batch.setStartDate(request.startDate());
        batch.setEndDate(request.endDate());
        batch.setIntakeCapacity(request.intakeCapacity());

        Batch updated = batchRepository.save(batch);
        tenantAccessService.auditAction("UPDATE_BATCH", "batch", updated.getId(), institution.getId());
        return BatchResponse.from(updated);
    }

    @Override
    @Transactional
    public BatchResponse deactivateBatch(UUID id) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(null, WRITE_ROLES);
        Batch batch = batchRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));

        batch.setStatus(EntityStatus.INACTIVE);
        Batch updated = batchRepository.save(batch);
        tenantAccessService.auditAction("DEACTIVATE_BATCH", "batch", updated.getId(), institution.getId());
        return BatchResponse.from(updated);
    }

    private void validateDateRange(BatchRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("End date must be on or after start date");
        }
    }
}
