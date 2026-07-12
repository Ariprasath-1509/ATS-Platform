package com.meridian.search.config;

import org.opensearch.client.opensearch.OpenSearchClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Explicit index mapping instead of leaning on OpenSearch's dynamic-mapping
 * guesses, same spirit as Flyway migrations being explicit rather than
 * Hibernate ddl-auto.
 */
@Component
public class IndexInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(IndexInitializer.class);
    public static final String CANDIDATES_INDEX = "candidates";

    private final OpenSearchClient client;

    public IndexInitializer(OpenSearchClient client) {
        this.client = client;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        boolean exists = client.indices().exists(e -> e.index(CANDIDATES_INDEX)).value();
        if (exists) {
            log.info("OpenSearch index '{}' already exists", CANDIDATES_INDEX);
            return;
        }

        client.indices().create(c -> c
                .index(CANDIDATES_INDEX)
                .mappings(m -> m
                        .properties("organizationId", p -> p.keyword(k -> k))
                        .properties("candidateId", p -> p.keyword(k -> k))
                        .properties("email", p -> p.keyword(k -> k))
                        .properties("firstName", p -> p.text(t -> t))
                        .properties("lastName", p -> p.text(t -> t))
                        .properties("fullName", p -> p.text(t -> t))
                        .properties("phone", p -> p.keyword(k -> k))
                        .properties("resumeText", p -> p.text(t -> t))
                        .properties("location", p -> p.text(t -> t.fields("keyword", f -> f.keyword(k -> k))))
                        .properties("status", p -> p.keyword(k -> k))
                        .properties("createdAt", p -> p.date(d -> d))
                )
        );
        log.info("Created OpenSearch index '{}'", CANDIDATES_INDEX);
    }
}
