package com.admitflow.service.impl;

import com.admitflow.dto.request.CourseRequest;
import com.admitflow.dto.response.CourseResponse;
import com.admitflow.dto.response.PageResponse;
import com.admitflow.entity.Course;
import com.admitflow.entity.EntityStatus;
import com.admitflow.entity.Institution;
import com.admitflow.exception.DuplicateResourceException;
import com.admitflow.exception.ResourceNotFoundException;
import com.admitflow.repository.BatchRepository;
import com.admitflow.repository.CourseRepository;
import com.admitflow.security.RoleCode;
import com.admitflow.security.TenantAccessService;
import com.admitflow.service.CourseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CourseServiceImpl implements CourseService {

    private static final String[] WRITE_ROLES = {
            RoleCode.INSTITUTION_ADMIN,
            RoleCode.ADMISSION_MANAGER
    };

    private final CourseRepository courseRepository;
    private final BatchRepository batchRepository;
    private final TenantAccessService tenantAccessService;

    public CourseServiceImpl(
            CourseRepository courseRepository,
            BatchRepository batchRepository,
            TenantAccessService tenantAccessService
    ) {
        this.courseRepository = courseRepository;
        this.batchRepository = batchRepository;
        this.tenantAccessService = tenantAccessService;
    }

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(
                request.institutionId(), WRITE_ROLES);
        String normalizedCode = normalizeCode(request.courseCode());

        if (courseRepository.existsByInstitutionIdAndCourseCodeIgnoreCase(institution.getId(), normalizedCode)) {
            throw new DuplicateResourceException("Course code already exists in this institution");
        }

        Course course = new Course();
        course.setInstitution(institution);
        course.setCourseName(request.courseName().trim());
        course.setCourseCode(normalizedCode);
        course.setDescription(trimToNull(request.description()));
        course.setStatus(EntityStatus.ACTIVE);

        Course saved = courseRepository.save(course);
        tenantAccessService.auditAction("CREATE_COURSE", "course", saved.getId(), institution.getId());
        return CourseResponse.from(saved);
    }

    @Override
    public CourseResponse getCourseById(UUID id) {
        Institution institution = tenantAccessService.requireActiveInstitution(null);
        Course course = courseRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        return CourseResponse.from(course);
    }

    @Override
    public PageResponse<CourseResponse> listCourses(Pageable pageable) {
        Institution institution = tenantAccessService.requireActiveInstitution(null);
        Page<CourseResponse> page = courseRepository.findAllByInstitutionId(institution.getId(), pageable)
                .map(CourseResponse::from);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public CourseResponse updateCourse(UUID id, CourseRequest request) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(
                request.institutionId(), WRITE_ROLES);
        Course course = courseRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        String normalizedCode = normalizeCode(request.courseCode());
        if (courseRepository.existsByInstitutionIdAndCourseCodeIgnoreCaseAndIdNot(
                institution.getId(), normalizedCode, course.getId())) {
            throw new DuplicateResourceException("Course code already exists in this institution");
        }

        course.setCourseName(request.courseName().trim());
        course.setCourseCode(normalizedCode);
        course.setDescription(trimToNull(request.description()));

        Course updated = courseRepository.save(course);
        tenantAccessService.auditAction("UPDATE_COURSE", "course", updated.getId(), institution.getId());
        return CourseResponse.from(updated);
    }

    @Override
    @Transactional
    public CourseResponse deactivateCourse(UUID id) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(null, WRITE_ROLES);
        Course course = courseRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        course.setStatus(EntityStatus.INACTIVE);
        Course updated = courseRepository.save(course);
        tenantAccessService.auditAction("DEACTIVATE_COURSE", "course", updated.getId(), institution.getId());
        return CourseResponse.from(updated);
    }

    @Override
    @Transactional
    public void deleteCourse(UUID id) {
        Institution institution = tenantAccessService.requireActiveInstitutionWithAnyRole(null, WRITE_ROLES);
        Course course = courseRepository.findByIdAndInstitutionId(id, institution.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (batchRepository.existsByInstitutionIdAndCourseId(institution.getId(), course.getId())) {
            throw new DuplicateResourceException("Cannot delete course while batches exist; deactivate it instead");
        }

        courseRepository.delete(course);
        tenantAccessService.auditAction("DELETE_COURSE", "course", course.getId(), institution.getId());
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
