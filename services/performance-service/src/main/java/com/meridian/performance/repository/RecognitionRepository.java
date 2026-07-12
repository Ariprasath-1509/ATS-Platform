package com.meridian.performance.repository;

import com.meridian.performance.domain.Recognition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RecognitionRepository extends JpaRepository<Recognition, UUID> {
}
