package com.meridian.performance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "career_paths")
public class CareerPath {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "associate_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID associateId;

    @Column(name = "target_role", nullable = false)
    private String targetRole;

    @Column(name = "skill_gaps")
    private String skillGaps;

    @Column(nullable = false)
    private int progress;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CareerPath() {
    }

    public CareerPath(UUID organizationId, UUID associateId, String targetRole, String skillGaps) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.associateId = associateId;
        this.targetRole = targetRole;
        this.skillGaps = skillGaps;
        this.progress = 0;
        this.updatedAt = Instant.now();
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getAssociateId() {
        return associateId;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public String getSkillGaps() {
        return skillGaps;
    }

    public void setSkillGaps(String skillGaps) {
        this.skillGaps = skillGaps;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
