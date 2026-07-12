package com.meridian.analytics.repository;

import com.meridian.analytics.domain.EventCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EventCountRepository extends JpaRepository<EventCount, UUID> {

    /**
     * Atomic upsert — INSERT ... ON CONFLICT is the whole point here: five
     * Kafka listener threads can all be incrementing counts concurrently for
     * the same (org, event type, day), and this is a single round trip with
     * no read-then-write race.
     */
    @Modifying
    @Query(value = """
            INSERT INTO event_counts (id, organization_id, event_type, occurred_date, count)
            VALUES (gen_random_uuid(), :organizationId, :eventType, :occurredDate, 1)
            ON CONFLICT (organization_id, event_type, occurred_date)
            DO UPDATE SET count = event_counts.count + 1
            """, nativeQuery = true)
    void increment(@Param("organizationId") UUID organizationId, @Param("eventType") String eventType, @Param("occurredDate") LocalDate occurredDate);

    @Query("""
            SELECT e.eventType AS eventType, SUM(e.count) AS total
            FROM EventCount e
            WHERE e.organizationId = :organizationId AND e.occurredDate BETWEEN :from AND :to
            GROUP BY e.eventType
            """)
    List<EventTypeTotal> summarize(@Param("organizationId") UUID organizationId, @Param("from") LocalDate from, @Param("to") LocalDate to);
}
