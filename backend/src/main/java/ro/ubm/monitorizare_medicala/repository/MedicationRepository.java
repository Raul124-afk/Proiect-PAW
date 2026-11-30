package ro.ubm.monitorizare_medicala.repository;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;

import ro.ubm.monitorizare_medicala.model.Medication;

public interface MedicationRepository
        extends JpaRepository<Medication, Long>, JpaSpecificationExecutor<Medication> {
    @Override
    @EntityGraph(attributePaths = {"patient", "prescribedBy", "updatedBy"})
    Page<Medication> findAll(Specification<Medication> spec, Pageable pageable);
}
