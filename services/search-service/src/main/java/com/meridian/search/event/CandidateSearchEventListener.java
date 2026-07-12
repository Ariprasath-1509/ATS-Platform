package com.meridian.search.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meridian.search.config.IndexInitializer;
import com.meridian.search.domain.CandidateDocument;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Upserts by candidateId as the OpenSearch document _id — idempotent by
 * construction, so a backfill replay just overwrites the same doc rather
 * than duplicating it.
 */
@Component
public class CandidateSearchEventListener {

    private static final Logger log = LoggerFactory.getLogger(CandidateSearchEventListener.class);

    private final OpenSearchClient client;
    private final ObjectMapper objectMapper;

    public CandidateSearchEventListener(OpenSearchClient client, ObjectMapper objectMapper) {
        this.client = client;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "candidate-created", groupId = "search-service")
    public void onCandidateCreated(String payload) {
        try {
            var event = objectMapper.readValue(payload, CandidateCreatedEvent.class);
            String fullName = (event.firstName() + " " + event.lastName()).trim();
            var document = new CandidateDocument(event.candidateId(), event.organizationId(), event.email(),
                    event.firstName(), event.lastName(), fullName, event.phone(), event.resumeText(),
                    event.location(), event.status(), event.occurredAt());

            client.index(i -> i
                    .index(IndexInitializer.CANDIDATES_INDEX)
                    .id(event.candidateId().toString())
                    .document(document));
        } catch (Exception e) {
            log.warn("Failed to process candidate-created event: {}", e.getMessage());
        }
    }
}
