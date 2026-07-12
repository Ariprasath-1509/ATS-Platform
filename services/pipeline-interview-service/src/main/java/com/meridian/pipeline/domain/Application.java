package com.meridian.pipeline.domain;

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
@Table(name = "applications")
public class Application {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "candidate_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID candidateId;

    @Column(name = "requisition_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID requisitionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    @Enumerated(EnumType.STRING)
    @Column(name = "pipeline_stage", nullable = false)
    private PipelineStage pipelineStage = PipelineStage.SOURCING;

    @Column(name = "submitted_by_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID submittedById;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "match_score")
    private Integer matchScore;

    @Column(name = "match_verdict")
    private String matchVerdict;

    @Column(name = "screened_at")
    private Instant screenedAt;

    @Column(name = "client_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "client_review_status")
    private ClientReviewStatus clientReviewStatus;

    @Column(name = "shared_with_client_at")
    private Instant sharedWithClientAt;

    @Column(name = "shared_by_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID sharedById;

    @Column(name = "client_feedback_at")
    private Instant clientFeedbackAt;

    @Column(name = "client_feedback_by_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientFeedbackById;

    @Column(name = "client_feedback_notes")
    private String clientFeedbackNotes;

    protected Application() {
    }

    public Application(UUID organizationId, UUID candidateId, UUID requisitionId, UUID submittedById) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.candidateId = candidateId;
        this.requisitionId = requisitionId;
        this.submittedById = submittedById;
        this.status = ApplicationStatus.SUBMITTED;
        this.pipelineStage = PipelineStage.SOURCING;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getCandidateId() {
        return candidateId;
    }

    public UUID getRequisitionId() {
        return requisitionId;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public PipelineStage getPipelineStage() {
        return pipelineStage;
    }

    public void setPipelineStage(PipelineStage pipelineStage) {
        this.pipelineStage = pipelineStage;
    }

    public UUID getSubmittedById() {
        return submittedById;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Integer getMatchScore() {
        return matchScore;
    }

    public String getMatchVerdict() {
        return matchVerdict;
    }

    public Instant getScreenedAt() {
        return screenedAt;
    }

    public void recordScreening(int matchScore, String matchVerdict) {
        this.matchScore = matchScore;
        this.matchVerdict = matchVerdict;
        this.screenedAt = Instant.now();
    }

    public UUID getClientId() {
        return clientId;
    }

    public ClientReviewStatus getClientReviewStatus() {
        return clientReviewStatus;
    }

    public Instant getSharedWithClientAt() {
        return sharedWithClientAt;
    }

    public UUID getSharedById() {
        return sharedById;
    }

    public Instant getClientFeedbackAt() {
        return clientFeedbackAt;
    }

    public UUID getClientFeedbackById() {
        return clientFeedbackById;
    }

    public String getClientFeedbackNotes() {
        return clientFeedbackNotes;
    }

    public void shareWithClient(UUID clientId, UUID sharedById) {
        this.clientId = clientId;
        this.clientReviewStatus = ClientReviewStatus.SHARED;
        this.sharedWithClientAt = Instant.now();
        this.sharedById = sharedById;
    }

    public void recordClientFeedback(ClientReviewStatus outcome, String notes, UUID actorId) {
        this.clientReviewStatus = outcome;
        this.clientFeedbackAt = Instant.now();
        this.clientFeedbackById = actorId;
        this.clientFeedbackNotes = notes;
    }
}
