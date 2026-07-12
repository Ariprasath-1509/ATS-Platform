package com.meridian.pipeline.domain;

/** Request/method parameter only -- never persisted as its own column, mirroring ats-portal's derive-from-status-and-scorecard approach. */
public enum InterviewOutcome {
    PASS,
    REJECT,
    NO_SHOW
}
