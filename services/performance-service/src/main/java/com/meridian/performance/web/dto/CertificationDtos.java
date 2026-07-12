package com.meridian.performance.web.dto;

import com.meridian.performance.domain.Certification;
import com.meridian.performance.domain.CertificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class CertificationDtos {

    private CertificationDtos() {
    }

    public record CreateCertificationRequest(@NotNull UUID associateId, @NotBlank String name, String issuer, LocalDate validUntil) {
    }

    public record CertificationResponse(UUID id, UUID associateId, String name, String issuer, LocalDate validUntil,
                                         CertificationStatus status, Instant createdAt) {
        public static CertificationResponse from(Certification c) {
            return new CertificationResponse(c.getId(), c.getAssociateId(), c.getName(), c.getIssuer(),
                    c.getValidUntil(), c.getStatus(), c.getCreatedAt());
        }
    }
}
