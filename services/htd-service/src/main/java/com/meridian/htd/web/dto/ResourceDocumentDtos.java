package com.meridian.htd.web.dto;

import com.meridian.htd.domain.DocumentType;
import com.meridian.htd.domain.HtdResourceDocument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class ResourceDocumentDtos {

    private ResourceDocumentDtos() {
    }

    public record AddDocumentRequest(@NotNull UUID batchResourceId, @NotNull DocumentType documentType,
                                      @NotBlank String fileReference, @NotNull UUID uploadedById) {
    }

    public record DocumentResponse(UUID id, UUID batchResourceId, DocumentType documentType, String fileReference,
                                    UUID uploadedById, Instant createdAt) {
        public static DocumentResponse from(HtdResourceDocument d) {
            return new DocumentResponse(d.getId(), d.getBatchResourceId(), d.getDocumentType(), d.getFileReference(), d.getUploadedById(), d.getCreatedAt());
        }
    }
}
