package com.meridian.notification.repository;

import com.meridian.notification.domain.UserRoleMirror;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRoleMirrorRepository extends JpaRepository<UserRoleMirror, UUID> {

    List<UserRoleMirror> findByOrganizationIdAndRole(UUID organizationId, String role);
}
