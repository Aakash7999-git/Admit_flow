package com.admitflow.repository;

import com.admitflow.entity.Batch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Tenant-aware repository for {@link Batch}.
 * Application-facing operations must always pass the authenticated {@code institutionId}.
 */
public interface BatchRepository extends JpaRepository<Batch, UUID> {

    Optional<Batch> findByIdAndInstitutionId(UUID id, UUID institutionId);

    Page<Batch> findAllByInstitutionId(UUID institutionId, Pageable pageable);

    Page<Batch> findAllByInstitutionIdAndCourseId(UUID institutionId, UUID courseId, Pageable pageable);

    boolean existsByInstitutionIdAndCourseIdAndBatchNameIgnoreCaseAndAcademicYear(
            UUID institutionId, UUID courseId, String batchName, String academicYear);

    boolean existsByInstitutionIdAndCourseIdAndBatchNameIgnoreCaseAndAcademicYearAndIdNot(
            UUID institutionId, UUID courseId, String batchName, String academicYear, UUID id);

    boolean existsByInstitutionIdAndCourseId(UUID institutionId, UUID courseId);
}
