package com.meridian.performance.repository;

import com.meridian.performance.domain.CareerPath;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CareerPathRepository extends JpaRepository<CareerPath, UUID> {
}
