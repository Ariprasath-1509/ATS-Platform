package com.meridian.search.service;

import com.meridian.search.config.IndexInitializer;
import com.meridian.search.domain.CandidateDocument;
import com.meridian.search.web.dto.CandidateSearchResult;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CandidateSearchService {

    private final OpenSearchClient client;

    public CandidateSearchService(OpenSearchClient client) {
        this.client = client;
    }

    /**
     * The {@code organizationId} filter is the OpenSearch-equivalent of
     * Postgres RLS — OpenSearch has no per-query enforced policy of its own,
     * so this filter is unconditional and non-optional; there is no code
     * path here that runs a search without it.
     */
    public List<CandidateSearchResult> search(UUID organizationId, String q, String location, String status) {
        try {
            SearchResponse<CandidateDocument> response = client.search(s -> s
                    .index(IndexInitializer.CANDIDATES_INDEX)
                    .query(query -> query.bool(b -> {
                        b.filter(f -> f.term(t -> t.field("organizationId").value(FieldValue.of(organizationId.toString()))));
                        if (status != null && !status.isBlank()) {
                            b.filter(f -> f.term(t -> t.field("status").value(FieldValue.of(status))));
                        }
                        if (location != null && !location.isBlank()) {
                            b.filter(f -> f.term(t -> t.field("location.keyword").value(FieldValue.of(location))));
                        }
                        if (q != null && !q.isBlank()) {
                            b.must(m -> m.multiMatch(mm -> mm
                                    .query(q)
                                    .fields("fullName", "email", "resumeText", "location")));
                        }
                        return b;
                    })), CandidateDocument.class);

            return response.hits().hits().stream()
                    .map(hit -> CandidateSearchResult.from(hit.source(), hit.score()))
                    .toList();
        } catch (Exception e) {
            throw new IllegalStateException("Search query failed: " + e.getMessage(), e);
        }
    }
}
