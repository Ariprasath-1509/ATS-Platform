package com.meridian.search.domain;

import java.time.Instant;
import java.util.UUID;

/** Shape of a document in the OpenSearch {@code candidates} index — see {@link com.meridian.search.config.IndexInitializer} for the mapping. */
public record CandidateDocument(
        UUID candidateId,
        UUID organizationId,
        String email,
        String firstName,
        String lastName,
        String fullName,
        String phone,
        String resumeText,
        String location,
        String status,
        Instant createdAt
) {
}
