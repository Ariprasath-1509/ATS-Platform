package com.meridian.deployment.repository;

import com.meridian.deployment.domain.ProjectAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProjectAllocationRepository extends JpaRepository<ProjectAllocation, UUID> {
}
