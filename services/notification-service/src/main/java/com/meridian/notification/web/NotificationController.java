package com.meridian.notification.web;

import com.meridian.notification.security.CurrentOrgResolver;
import com.meridian.notification.security.CurrentUserResolver;
import com.meridian.notification.service.NotificationService;
import com.meridian.notification.web.dto.NotificationResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final CurrentOrgResolver currentOrgResolver;
    private final CurrentUserResolver currentUserResolver;

    public NotificationController(NotificationService notificationService, CurrentOrgResolver currentOrgResolver,
                                   CurrentUserResolver currentUserResolver) {
        this.notificationService = notificationService;
        this.currentOrgResolver = currentOrgResolver;
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping
    public List<NotificationResponse> listMine(@AuthenticationPrincipal Jwt jwt) {
        return notificationService.listMine(currentOrgResolver.resolve(jwt), currentUserResolver.resolve(jwt)).stream()
                .map(NotificationResponse::from).toList();
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return NotificationResponse.from(notificationService.markRead(currentOrgResolver.resolve(jwt), currentUserResolver.resolve(jwt), id));
    }
}
