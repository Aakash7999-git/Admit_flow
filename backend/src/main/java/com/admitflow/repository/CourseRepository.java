package com.admitflow.repository;

import com.admitflow.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Tenant-aware repository for {@link Course}.
 * Application-facing operations must always pass the authenticated {@code institutionId}.
 */
public interface CourseRepository extends JpaRepository<Course, UUID> {

    Optional<Course> findByIdAndInstitutionId(UUID id, UUID institutionId);

    Page<Course> findAllByInstitutionId(UUID institutionId, Pageable pageable);

    boolean existsByInstitutionIdAndCourseCodeIgnoreCase(UUID institutionId, String courseCode);

    boolean existsByInstitutionIdAndCourseCodeIgnoreCaseAndIdNot(UUID institutionId, String courseCode, UUID id);
}
