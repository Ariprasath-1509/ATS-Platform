package com.meridian.sourcing.web.dto;

import com.meridian.sourcing.service.CandidateService;

import java.util.UUID;

public record CandidateMatchResponse(UUID candidateId, String fullName, String email, int matchScore, String verdict) {
    public static CandidateMatchResponse from(CandidateService.CandidateMatch m) {
        var c = m.candidate();
        return new CandidateMatchResponse(c.getId(), c.getFirstName() + " " + c.getLastName(), c.getEmail(), m.matchScore(), m.verdict());
    }
}
