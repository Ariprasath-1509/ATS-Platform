package com.meridian.sourcing.repository;

import com.meridian.sourcing.domain.TalentPool;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TalentPoolRepository extends JpaRepository<TalentPool, UUID> {
}
