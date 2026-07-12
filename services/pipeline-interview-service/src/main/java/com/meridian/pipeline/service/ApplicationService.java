package com.meridian.pipeline.service;

import com.meridian.pipeline.domain.Application;
import com.meridian.pipeline.domain.ApplicationHistory;
import com.meridian.pipeline.domain.ApplicationStatus;
import com.meridian.pipeline.domain.ClientReviewStatus;
import com.meridian.pipeline.domain.PipelineStage;
import com.meridian.pipeline.event.EventPublisher;
import com.meridian.pipeline.repository.ApplicationHistoryRepository;
import com.meridian.pipeline.repository.ApplicationRepository;
import com.meridian.pipeline.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

@Service
public class ApplicationService {

    private static final Set<ClientReviewStatus> CLIENT_ALLOWED_OUTCOMES =
            Set.of(ClientReviewStatus.SELECTED, ClientReviewStatus.REJECTED, ClientReviewStatus.HELD);

    private final ApplicationRepository applicationRepository;
    private final ApplicationHistoryRepository applicationHistoryRepository;
    private final TenantContext tenantContext;
    private final EventPublisher eventPublisher;
    private final ScreeningService screeningService;
    private final RequisitionClientMirrorService requisitionClientMirrorService;

    public ApplicationService(ApplicationRepository applicationRepository,
                               ApplicationHistoryRepository applicationHistoryRepository,
                               TenantContext tenantContext,
                               EventPublisher eventPublisher,
                               ScreeningService screeningService,
                               RequisitionClientMirrorService requisitionClientMirrorService) {
        this.applicationRepository = applicationRepository;
        this.applicationHistoryRepository = applicationHistoryRepository;
        this.tenantContext = tenantContext;
        this.eventPublisher = eventPublisher;
        this.screeningService = screeningService;
        this.requisitionClientMirrorService = requisitionClientMirrorService;
    }

    @Transactional
    public Application submit(UUID organizationId, UUID candidateId, UUID requisitionId, UUID submittedById) {
        tenantContext.applyCurrentOrg(organizationId);

        applicationRepository.findByCandidateIdAndRequisitionId(candidateId, requisitionId).ifPresent(existing -> {
            throw new IllegalArgumentException(
                    "Candidate " + candidateId + " has already applied to requisition " + requisitionId
                            + " (application " + existing.getId() + ")");
        });

        Application application = applicationRepository.save(
                new Application(organizationId, candidateId, requisitionId, submittedById));

        applicationHistoryRepository.save(new ApplicationHistory(
                organizationId, application.getId(), null, ApplicationStatus.SUBMITTED, submittedById));

        eventPublisher.publishApplicationCreated(organizationId, application.getId(), candidateId, requisitionId);

        return application;
    }

    /**
     * Writes the history row for this transition *before* updating current
     * state, in the same transaction — this is the fix for the pilot's bug
     * where a second status change silently overwrote the first transition's
     * actor/timestamp with no record it ever happened.
     */
    @Transactional
    public Application updateStatus(UUID organizationId, UUID applicationId, ApplicationStatus newStatus, UUID actorId) {
        tenantContext.applyCurrentOrg(organizationId);

        Application application = getOrThrow(applicationId);
        ApplicationStatus previousStatus = application.getStatus();

        applicationHistoryRepository.save(
                new ApplicationHistory(organizationId, applicationId, previousStatus, newStatus, actorId));

        application.setStatus(newStatus);
        application.setPipelineStage(stageFor(newStatus));
        return application;
    }

    private static final Set<ApplicationStatus> WITHDRAWABLE_STATUSES = Set.of(ApplicationStatus.SUBMITTED, ApplicationStatus.IN_REVIEW);

    /** Guarded to early-stage applications — once interviewing/offered has started, use the status workflow instead of withdrawing. */
    @Transactional
    public Application withdraw(UUID organizationId, UUID applicationId, UUID actorId) {
        tenantContext.applyCurrentOrg(organizationId);
        Application application = getOrThrow(applicationId);
        if (!WITHDRAWABLE_STATUSES.contains(application.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot withdraw an application in status " + application.getStatus() + " — only SUBMITTED or IN_REVIEW applications can be withdrawn");
        }
        return updateStatus(organizationId, applicationId, ApplicationStatus.WITHDRAWN, actorId);
    }

    @Transactional(readOnly = true)
    public List<Application> listApplications(UUID organizationId, UUID scopedClientId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        return applicationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Application getApplication(UUID organizationId, UUID scopedClientId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        return getOrThrow(id);
    }

    /** Staff-only action (see ApplicationController's role gate) — makes the application visible to the client the requisition belongs to. */
    @Transactional
    public Application shareWithClient(UUID organizationId, UUID applicationId, UUID sharedById) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(null);
        Application application = getOrThrow(applicationId);
        UUID clientId = requisitionClientMirrorService.resolveClientId(organizationId, application.getRequisitionId())
                .orElseThrow(() -> new IllegalStateException(
                        "Requisition " + application.getRequisitionId() + " has no known client yet — try again shortly"));
        application.shareWithClient(clientId, sharedById);
        return application;
    }

    /** CLIENT-scoped callers may only record SELECTED/REJECTED/HELD on their own client's applications, enforced by both this guard and RLS. */
    @Transactional
    public Application recordClientFeedback(UUID organizationId, UUID scopedClientId, UUID applicationId,
                                             ClientReviewStatus outcome, String notes, UUID actorId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);

        if (scopedClientId != null && !CLIENT_ALLOWED_OUTCOMES.contains(outcome)) {
            throw new IllegalArgumentException("CLIENT-role callers may only set SELECTED, REJECTED, or HELD");
        }

        Application application = getOrThrow(applicationId);
        if (application.getClientReviewStatus() == null) {
            throw new IllegalStateException("Application has not been shared with a client yet");
        }
        application.recordClientFeedback(outcome, notes, actorId);
        return application;
    }

    @Transactional(readOnly = true)
    public List<ApplicationHistory> getHistory(UUID organizationId, UUID applicationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return applicationHistoryRepository.findByApplicationIdOrderByOccurredAtAsc(applicationId);
    }

    @Transactional
    public ScreeningService.ScreeningResult screen(UUID organizationId, UUID applicationId, String resumeText, String jdText) {
        tenantContext.applyCurrentOrg(organizationId);

        Application application = getOrThrow(applicationId);
        ScreeningService.ScreeningResult result = screeningService.screen(resumeText, jdText);
        application.recordScreening(result.matchScore(), result.verdict());

        eventPublisher.publishApplicationScreened(organizationId, applicationId, application.getCandidateId(), result.matchScore());

        return result;
    }

    private Application getOrThrow(UUID applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NoSuchElementException("Application not found: " + applicationId));
    }

    private PipelineStage stageFor(ApplicationStatus status) {
        return switch (status) {
            case SUBMITTED, IN_REVIEW -> PipelineStage.SOURCING;
            case INTERVIEWING -> PipelineStage.INTERVIEW;
            case OFFERED -> PipelineStage.OFFER;
            case REJECTED, WITHDRAWN -> PipelineStage.SOURCING;
        };
    }
}
