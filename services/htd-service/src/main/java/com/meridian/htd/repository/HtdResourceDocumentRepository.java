package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdResourceDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HtdResourceDocumentRepository extends JpaRepository<HtdResourceDocument, UUID> {
    List<HtdResourceDocument> findByBatchResourceId(UUID batchResourceId);
}
