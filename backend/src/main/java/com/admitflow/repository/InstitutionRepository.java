package com.admitflow.repository;

import com.admitflow.entity.Institution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link Institution}. Cross-institution listing is restricted to platform administrators.
 */
public interface InstitutionRepository extends JpaRepository<Institution, UUID> {

    boolean existsByInstitutionCodeIgnoreCase(String institutionCode);

    boolean existsByInstitutionCodeIgnoreCaseAndIdNot(String institutionCode, UUID id);

    Optional<Institution> findByInstitutionCodeIgnoreCase(String institutionCode);

    Page<Institution> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
