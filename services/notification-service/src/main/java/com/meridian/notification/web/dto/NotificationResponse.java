package com.meridian.notification.web.dto;

import com.meridian.notification.domain.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(UUID id, String eventType, String message, boolean read, Instant createdAt) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getEventType(), n.getMessage(), n.isRead(), n.getCreatedAt());
    }
}
