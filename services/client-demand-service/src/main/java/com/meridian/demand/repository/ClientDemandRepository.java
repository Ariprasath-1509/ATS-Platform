package com.meridian.demand.repository;

import com.meridian.demand.domain.ClientDemand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ClientDemandRepository extends JpaRepository<ClientDemand, UUID> {

    boolean existsByProjectId(UUID projectId);

    @Query("""
            SELECT CAST(d.status AS string) AS status, COUNT(d) AS total
            FROM ClientDemand d
            WHERE d.organizationId = :organizationId
            GROUP BY d.status
            """)
    List<DemandStatusCount> countByStatus(@Param("organizationId") UUID organizationId);
}
