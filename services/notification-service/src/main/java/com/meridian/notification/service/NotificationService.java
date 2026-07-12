package com.meridian.notification.service;

import com.meridian.notification.domain.Notification;
import com.meridian.notification.domain.UserRoleMirror;
import com.meridian.notification.repository.NotificationRepository;
import com.meridian.notification.repository.UserRoleMirrorRepository;
import com.meridian.notification.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRoleMirrorRepository userRoleMirrorRepository;
    private final TenantContext tenantContext;

    public NotificationService(NotificationRepository notificationRepository,
                                UserRoleMirrorRepository userRoleMirrorRepository, TenantContext tenantContext) {
        this.notificationRepository = notificationRepository;
        this.userRoleMirrorRepository = userRoleMirrorRepository;
        this.tenantContext = tenantContext;
    }

    /** Called only from the Kafka listeners — recipientId here is trusted because it came from another service's own event, not a caller-supplied request. */
    @Transactional
    public Notification create(UUID organizationId, UUID recipientId, String eventType, String message) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentUser(recipientId);
        return notificationRepository.save(new Notification(organizationId, recipientId, eventType, message));
    }

    /** Broadcasts to every user with the given role in the org, per the user_role_mirror roster kept in sync by onUserProvisioned. */
    @Transactional
    public void createForRole(UUID organizationId, String role, String eventType, String message) {
        tenantContext.applyCurrentOrg(organizationId);
        for (UserRoleMirror member : userRoleMirrorRepository.findByOrganizationIdAndRole(organizationId, role)) {
            create(organizationId, member.getUserId(), eventType, message);
        }
    }

    /** Upserts the (userId, role) roster entry consulted by createForRole — called from onUserProvisioned. */
    @Transactional
    public void recordUserRole(UUID userId, UUID organizationId, String role) {
        tenantContext.applyCurrentOrg(organizationId);
        userRoleMirrorRepository.save(new UserRoleMirror(userId, organizationId, role));
    }

    @Transactional(readOnly = true)
    public List<Notification> listMine(UUID organizationId, UUID currentUserId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentUser(currentUserId);
        return notificationRepository.findAll();
    }

    @Transactional
    public Notification markRead(UUID organizationId, UUID currentUserId, UUID notificationId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentUser(currentUserId);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NoSuchElementException("Notification not found: " + notificationId));
        notification.markRead();
        return notification;
    }
}
