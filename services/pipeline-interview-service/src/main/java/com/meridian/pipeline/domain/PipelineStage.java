package com.meridian.pipeline.domain;

/** Only the stages this service touches; OBO (Phase 1c) adds OFFER's downstream states. */
public enum PipelineStage {
    SOURCING,
    INTERVIEW,
    OFFER
}
