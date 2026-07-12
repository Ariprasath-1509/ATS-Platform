package com.meridian.demand.domain;

/** Only the stages this service touches; later phases add the rest as those services land. */
public enum AtsStage {
    CLIENT_DEMAND,
    REQUISITION
}
