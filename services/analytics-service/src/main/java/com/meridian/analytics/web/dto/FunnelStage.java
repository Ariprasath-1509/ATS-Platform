package com.meridian.analytics.web.dto;

public record FunnelStage(String stage, String eventType, long total) {
}
