package com.meridian.demand.repository;

import com.meridian.demand.domain.Requisition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RequisitionRepository extends JpaRepository<Requisition, UUID> {
    Optional<Requisition> findByClientDemandId(UUID clientDemandId);

    boolean existsByCostCenterId(UUID costCenterId);

    boolean existsByRoleTaxonomyId(UUID roleTaxonomyId);
}
