package com.meridian.sourcing.web.dto;

import com.meridian.sourcing.domain.Candidate;
import com.meridian.sourcing.domain.CandidateStatus;

import java.time.Instant;
import java.util.UUID;

public record CandidateResponse(
        UUID id, String email, String firstName, String lastName, String phone,
        String location, CandidateStatus status, Instant createdAt
) {
    public static CandidateResponse from(Candidate c) {
        return new CandidateResponse(c.getId(), c.getEmail(), c.getFirstName(), c.getLastName(),
                c.getPhone(), c.getLocation(), c.getStatus(), c.getCreatedAt());
    }
}
