package com.meridian.htd.repository;

import com.meridian.htd.domain.DemandClientMirror;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DemandClientMirrorRepository extends JpaRepository<DemandClientMirror, UUID> {
}
