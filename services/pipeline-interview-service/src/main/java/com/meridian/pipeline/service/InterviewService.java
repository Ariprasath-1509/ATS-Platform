package com.meridian.pipeline.service;

import com.meridian.pipeline.domain.Application;
import com.meridian.pipeline.domain.ApplicationStatus;
import com.meridian.pipeline.domain.Interview;
import com.meridian.pipeline.domain.InterviewOutcome;
import com.meridian.pipeline.domain.InterviewStatus;
import com.meridian.pipeline.event.EventPublisher;
import com.meridian.pipeline.repository.InterviewRepository;
import com.meridian.pipeline.security.TenantContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class InterviewService {

    private static final String PASSED_SCORECARD = "Passed — proceed to next round";
    private static final String REJECTED_SCORECARD = "Rejected — not proceeding";

    private final InterviewRepository interviewRepository;
    private final TenantContext tenantContext;
    private final EventPublisher eventPublisher;
    private final ApplicationService applicationService;

    public InterviewService(InterviewRepository interviewRepository, TenantContext tenantContext, EventPublisher eventPublisher,
                             ApplicationService applicationService) {
        this.interviewRepository = interviewRepository;
        this.tenantContext = tenantContext;
        this.eventPublisher = eventPublisher;
        this.applicationService = applicationService;
    }

    /**
     * Two checks the pilot's audit named explicitly: (a) the same application
     * can't have the same round scheduled twice, (b) the same panelist can't
     * be double-booked at an overlapping time anywhere else in the org.
     */
    @Transactional
    public Interview scheduleInterview(UUID organizationId, UUID applicationId, Integer round, UUID panelistId,
                                        Instant scheduledAt, Integer durationMinutes) {
        tenantContext.applyCurrentOrg(organizationId);

        boolean duplicateRound = interviewRepository.findByApplicationId(applicationId).stream()
                .anyMatch(existing -> existing.getRound().equals(round) && existing.getStatus() != InterviewStatus.CANCELLED);
        if (duplicateRound) {
            throw new IllegalArgumentException("Round " + round + " is already scheduled for this application");
        }

        int duration = durationMinutes != null ? durationMinutes : 60;
        Instant newStart = scheduledAt;
        Instant newEnd = scheduledAt.plus(duration, ChronoUnit.MINUTES);

        boolean panelistConflict = interviewRepository.findByPanelistIdAndStatus(panelistId, InterviewStatus.SCHEDULED).stream()
                .anyMatch(existing -> {
                    Instant existingStart = existing.getScheduledAt();
                    Instant existingEnd = existingStart.plus(existing.getDurationMinutes(), ChronoUnit.MINUTES);
                    return newStart.isBefore(existingEnd) && existingStart.isBefore(newEnd);
                });
        if (panelistConflict) {
            throw new IllegalArgumentException("Panelist " + panelistId + " already has an overlapping interview scheduled");
        }

        return interviewRepository.save(new Interview(organizationId, applicationId, round, panelistId, scheduledAt, duration));
    }

    /**
     * outcome isn't a persisted column (mirrors ats-portal's own derive-from-status-and-scorecard
     * approach) -- it drives the interview's terminal status, the scorecard marker, and whether the
     * linked application cascades forward (PASS), backward to rejected (REJECT), or is untouched
     * (NO_SHOW, since a no-show isn't a completed interview at all).
     */
    @Transactional
    public Interview complete(UUID organizationId, UUID interviewId, InterviewOutcome outcome, String scorecardNotes,
                               Integer candidateNps, UUID actorId) {
        tenantContext.applyCurrentOrg(organizationId);
        Interview interview = getOrThrow(interviewId);

        switch (outcome) {
            case PASS -> {
                interview.setStatus(InterviewStatus.COMPLETED);
                interview.setScorecardNotes(scorecardNotes != null ? scorecardNotes : PASSED_SCORECARD);
                interview.setCandidateNps(candidateNps);
                applicationService.updateStatus(organizationId, interview.getApplicationId(), ApplicationStatus.INTERVIEWING, actorId);
                eventPublisher.publishInterviewCompleted(organizationId, interview.getId(), interview.getApplicationId(), candidateNps);
            }
            case REJECT -> {
                interview.setStatus(InterviewStatus.COMPLETED);
                interview.setScorecardNotes(scorecardNotes != null ? scorecardNotes : REJECTED_SCORECARD);
                interview.setCandidateNps(candidateNps);
                applicationService.updateStatus(organizationId, interview.getApplicationId(), ApplicationStatus.REJECTED, actorId);
                eventPublisher.publishInterviewCompleted(organizationId, interview.getId(), interview.getApplicationId(), candidateNps);
                Application application = applicationService.getApplication(organizationId, null, interview.getApplicationId());
                eventPublisher.publishInterviewRejected(organizationId, interview.getApplicationId(), interview.getId(),
                        interview.getRound(), application.getSubmittedById());
            }
            case NO_SHOW -> {
                interview.setStatus(InterviewStatus.NO_SHOW);
                interview.setScorecardNotes(scorecardNotes);
                interview.setCandidateNps(candidateNps);
            }
        }

        return interview;
    }

    @Transactional
    public Interview cancel(UUID organizationId, UUID interviewId) {
        tenantContext.applyCurrentOrg(organizationId);
        Interview interview = getOrThrow(interviewId);
        interview.setStatus(InterviewStatus.CANCELLED);
        return interview;
    }

    @Transactional(readOnly = true)
    public Interview getInterview(UUID organizationId, UUID interviewId) {
        tenantContext.applyCurrentOrg(organizationId);
        return getOrThrow(interviewId);
    }

    /** Re-runs the same panelist double-booking check scheduleInterview does, excluding this interview from the conflict set. */
    @Transactional
    public Interview reschedule(UUID organizationId, UUID interviewId, Instant scheduledAt, UUID panelistId) {
        tenantContext.applyCurrentOrg(organizationId);
        Interview interview = getOrThrow(interviewId);

        Instant newStart = scheduledAt != null ? scheduledAt : interview.getScheduledAt();
        UUID newPanelistId = panelistId != null ? panelistId : interview.getPanelistId();
        Instant newEnd = newStart.plus(interview.getDurationMinutes(), ChronoUnit.MINUTES);

        boolean panelistConflict = interviewRepository.findByPanelistIdAndStatus(newPanelistId, InterviewStatus.SCHEDULED).stream()
                .filter(existing -> !existing.getId().equals(interviewId))
                .anyMatch(existing -> {
                    Instant existingStart = existing.getScheduledAt();
                    Instant existingEnd = existingStart.plus(existing.getDurationMinutes(), ChronoUnit.MINUTES);
                    return newStart.isBefore(existingEnd) && existingStart.isBefore(newEnd);
                });
        if (panelistConflict) {
            throw new IllegalArgumentException("Panelist " + newPanelistId + " already has an overlapping interview scheduled");
        }

        if (scheduledAt != null) {
            interview.setScheduledAt(scheduledAt);
        }
        if (panelistId != null) {
            interview.setPanelistId(panelistId);
        }
        return interview;
    }

    @Transactional(readOnly = true)
    public List<Interview> listInterviews(UUID organizationId, UUID applicationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return applicationId != null ? interviewRepository.findByApplicationId(applicationId) : interviewRepository.findAll();
    }

    /** Mirrors ats-portal's reportInterviews -- most-recent-first, capped at 2000 rows. */
    @Transactional(readOnly = true)
    public List<Interview> reportInterviews(UUID organizationId, Instant from, Instant to) {
        tenantContext.applyCurrentOrg(organizationId);
        return interviewRepository.findForReport(from, to, PageRequest.of(0, 2000));
    }

    private Interview getOrThrow(UUID interviewId) {
        return interviewRepository.findById(interviewId)
                .orElseThrow(() -> new NoSuchElementException("Interview not found: " + interviewId));
    }
}
