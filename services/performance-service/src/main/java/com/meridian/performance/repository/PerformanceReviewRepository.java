package com.meridian.performance.repository;

import com.meridian.performance.domain.PerformanceReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PerformanceReviewRepository extends JpaRepository<PerformanceReview, UUID> {
}
