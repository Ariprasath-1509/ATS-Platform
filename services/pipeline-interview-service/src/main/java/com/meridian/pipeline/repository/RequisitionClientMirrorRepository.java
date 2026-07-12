package com.meridian.pipeline.repository;

import com.meridian.pipeline.domain.RequisitionClientMirror;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RequisitionClientMirrorRepository extends JpaRepository<RequisitionClientMirror, UUID> {
}
