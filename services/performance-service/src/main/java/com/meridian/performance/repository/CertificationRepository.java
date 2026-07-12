package com.meridian.performance.repository;

import com.meridian.performance.domain.Certification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CertificationRepository extends JpaRepository<Certification, UUID> {
}
