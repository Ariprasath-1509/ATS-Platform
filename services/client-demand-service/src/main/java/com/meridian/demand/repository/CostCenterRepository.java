package com.meridian.demand.repository;

import com.meridian.demand.domain.CostCenter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CostCenterRepository extends JpaRepository<CostCenter, UUID> {
}
