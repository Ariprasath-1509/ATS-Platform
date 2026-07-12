package com.meridian.search.web.dto;

import com.meridian.search.domain.CandidateDocument;

import java.util.UUID;

public record CandidateSearchResult(UUID candidateId, String fullName, String email, String location, String status, Double score) {
    public static CandidateSearchResult from(CandidateDocument doc, Double score) {
        return new CandidateSearchResult(doc.candidateId(), doc.fullName(), doc.email(), doc.location(), doc.status(), score);
    }
}
