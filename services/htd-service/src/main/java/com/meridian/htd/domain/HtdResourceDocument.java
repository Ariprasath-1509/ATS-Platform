package com.meridian.htd.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "htd_resource_documents")
public class HtdResourceDocument {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "batch_resource_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID batchResourceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @Column(name = "file_reference", nullable = false)
    private String fileReference;

    @Column(name = "uploaded_by_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID uploadedById;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdResourceDocument() {
    }

    public HtdResourceDocument(UUID organizationId, UUID batchResourceId, DocumentType documentType,
                                String fileReference, UUID uploadedById) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.batchResourceId = batchResourceId;
        this.documentType = documentType;
        this.fileReference = fileReference;
        this.uploadedById = uploadedById;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getBatchResourceId() {
        return batchResourceId;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public String getFileReference() {
        return fileReference;
    }

    public UUID getUploadedById() {
        return uploadedById;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
