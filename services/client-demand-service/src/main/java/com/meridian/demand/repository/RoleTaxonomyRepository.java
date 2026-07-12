package com.meridian.demand.repository;

import com.meridian.demand.domain.RoleTaxonomy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RoleTaxonomyRepository extends JpaRepository<RoleTaxonomy, UUID> {
}
