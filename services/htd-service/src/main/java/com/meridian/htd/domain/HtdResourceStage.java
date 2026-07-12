package com.meridian.htd.domain;

/**
 * Full lifecycle up front so Phase 2b (RFD/deployment) doesn't need an
 * enum-extending migration; this phase only drives resources as far as
 * MOCK_EVALUATION. See BatchResourceService for the forward-only transition
 * rule enforced on top of this enum (the enum alone only limits legal
 * values, not legal transitions).
 */
public enum HtdResourceStage {
    ONBOARDING,
    TRAINING,
    MOCK_EVALUATION,
    RFD,
    DEPLOYED,
    EXITED
}
