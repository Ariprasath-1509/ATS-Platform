package com.meridian.sourcing.service;

import com.meridian.sourcing.domain.Candidate;
import com.meridian.sourcing.domain.CandidateStatus;
import com.meridian.sourcing.event.EventPublisher;
import com.meridian.sourcing.repository.CandidateRepository;
import com.meridian.sourcing.security.TenantContext;
import com.meridian.sourcing.web.dto.BulkCandidateRow;
import com.meridian.sourcing.web.dto.BulkFailure;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class CandidateService {

    /** Mirrors ats-portal's jd-candidate-search.ts scan cap. */
    private static final int MAX_CANDIDATES_SCANNED = 300;

    private final CandidateRepository candidateRepository;
    private final TenantContext tenantContext;
    private final EventPublisher eventPublisher;
    private final ScreeningService screeningService;

    public CandidateService(CandidateRepository candidateRepository, TenantContext tenantContext,
                             EventPublisher eventPublisher, ScreeningService screeningService) {
        this.candidateRepository = candidateRepository;
        this.tenantContext = tenantContext;
        this.eventPublisher = eventPublisher;
        this.screeningService = screeningService;
    }

    @Transactional
    public Candidate createCandidate(UUID organizationId, String email, String firstName, String lastName,
                                      String phone, String resumeText, String location) {
        return createCandidate(organizationId, email, firstName, lastName, phone, resumeText, location, false);
    }

    /** skipDuplicates: reuse the existing dedupe-hash match instead of throwing -- used by the bulk-upload flow. */
    @Transactional
    public Candidate createCandidate(UUID organizationId, String email, String firstName, String lastName,
                                      String phone, String resumeText, String location, boolean skipDuplicates) {
        tenantContext.applyCurrentOrg(organizationId);

        String dedupeHash = computeDedupeHash(resumeText != null && !resumeText.isBlank() ? resumeText : email);
        List<Candidate> existingMatches = candidateRepository.findByDedupeHash(dedupeHash);
        if (!existingMatches.isEmpty()) {
            if (skipDuplicates) {
                return existingMatches.get(0);
            }
            throw new IllegalArgumentException(
                    "Likely duplicate candidate: matches dedupe hash of existing candidate " + existingMatches.get(0).getId());
        }

        Candidate candidate = new Candidate(organizationId, email, firstName, lastName, phone, resumeText, dedupeHash, location);
        Candidate saved = candidateRepository.save(candidate);
        eventPublisher.publishCandidateCreated(saved);
        return saved;
    }

    /** Mirrors ats-portal's bulk-upload route: per-row try/catch, capped at 50 rows by the request DTO's @Size. */
    @Transactional
    public BulkResult createCandidatesBulk(UUID organizationId, List<BulkCandidateRow> rows, boolean skipDuplicates) {
        List<Candidate> succeeded = new ArrayList<>();
        List<BulkFailure> failed = new ArrayList<>();

        for (BulkCandidateRow row : rows) {
            try {
                Candidate candidate = createCandidate(organizationId, row.email(), row.firstName(), row.lastName(),
                        row.phone(), row.resumeText(), row.location(), skipDuplicates);
                succeeded.add(candidate);
            } catch (Exception e) {
                failed.add(new BulkFailure(row.email(), e.getMessage()));
            }
        }

        return new BulkResult(succeeded, failed);
    }

    public record BulkResult(List<Candidate> succeeded, List<BulkFailure> failed) {
    }

    /** Best-effort compensating action for the frontend's bulk-upload rollback when application submission fails. */
    @Transactional
    public void deleteCandidate(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        candidateRepository.deleteById(id);
    }

    /**
     * Deliberately excludes {@code email} -- {@code dedupeHash} is derived from
     * resumeText (falling back to email) at create time, and silently changing
     * email here would desync it from the hash without recomputing.
     */
    @Transactional
    public Candidate updateCandidate(UUID organizationId, UUID id, String firstName, String lastName,
                                      String phone, String resumeText, String location) {
        tenantContext.applyCurrentOrg(organizationId);
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Candidate not found: " + id));
        if (firstName != null) {
            candidate.setFirstName(firstName);
        }
        if (lastName != null) {
            candidate.setLastName(lastName);
        }
        if (phone != null) {
            candidate.setPhone(phone);
        }
        if (resumeText != null) {
            candidate.setResumeText(resumeText);
        }
        if (location != null) {
            candidate.setLocation(location);
        }
        return candidate;
    }

    /**
     * Republishes a candidate-created event for every existing candidate in the
     * org so search-service's consumer can backfill an index without any
     * special-casing between a live create and a replay.
     */
    @Transactional(readOnly = true)
    public int reindexAll(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        List<Candidate> candidates = candidateRepository.findAll();
        candidates.forEach(eventPublisher::publishCandidateCreated);
        return candidates.size();
    }

    @Transactional(readOnly = true)
    public List<Candidate> listCandidates(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return candidateRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Candidate getCandidate(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        return candidateRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Candidate not found: " + id));
    }

    /** Candidates not currently in any talent pool. */
    @Transactional(readOnly = true)
    public List<Candidate> bench(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return candidateRepository.findBench();
    }

    public record CandidateMatch(Candidate candidate, int matchScore, String verdict) {
    }

    @Transactional(readOnly = true)
    public List<CandidateMatch> searchByJd(UUID organizationId, String jdText, int limit) {
        tenantContext.applyCurrentOrg(organizationId);

        List<Candidate> pool = candidateRepository.findByStatus(CandidateStatus.ACTIVE, PageRequest.of(0, MAX_CANDIDATES_SCANNED));

        return pool.stream()
                .map(c -> {
                    var result = screeningService.screen(c.getResumeText(), jdText);
                    return new CandidateMatch(c, result.matchScore(), result.verdict());
                })
                .sorted(Comparator.comparingInt(CandidateMatch::matchScore).reversed())
                .limit(limit)
                .toList();
    }

    private String computeDedupeHash(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
