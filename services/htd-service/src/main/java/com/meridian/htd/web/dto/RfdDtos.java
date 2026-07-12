package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdRfdResource;
import com.meridian.htd.domain.RfdResourceStatus;

import java.time.Instant;
import java.util.UUID;

public final class RfdDtos {

    private RfdDtos() {
    }

    public record MarkReadyRequest(String skillSummary) {
    }

    public record RfdResourceResponse(UUID id, UUID batchResourceId, RfdResourceStatus status, String skillSummary, Instant createdAt) {
        public static RfdResourceResponse from(HtdRfdResource r) {
            return new RfdResourceResponse(r.getId(), r.getBatchResourceId(), r.getStatus(), r.getSkillSummary(), r.getCreatedAt());
        }
    }
}
