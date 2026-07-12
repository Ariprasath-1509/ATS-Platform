package com.meridian.identity.web;

import com.meridian.identity.service.UserProvisioningService;
import com.meridian.identity.web.dto.AppUserResponse;
import com.meridian.identity.web.dto.CreateUserRequest;
import com.meridian.identity.web.dto.UpdateUserRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/identity/organizations/{orgId}/users")
public class UserController {

    private final UserProvisioningService userProvisioningService;

    public UserController(UserProvisioningService userProvisioningService) {
        this.userProvisioningService = userProvisioningService;
    }

    @PostMapping
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public ResponseEntity<AppUserResponse> provisionUser(@PathVariable UUID orgId,
                                                          @Valid @RequestBody CreateUserRequest request) {
        var user = userProvisioningService.provisionUser(
                orgId, request.email(), request.displayName(), request.role(), request.temporaryPassword(), request.clientId());
        return ResponseEntity.status(HttpStatus.CREATED).body(AppUserResponse.from(user));
    }

    @GetMapping
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public List<AppUserResponse> listUsers(@PathVariable UUID orgId) {
        return userProvisioningService.listUsers(orgId).stream().map(AppUserResponse::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public AppUserResponse getUser(@PathVariable UUID orgId, @PathVariable UUID id) {
        return AppUserResponse.from(userProvisioningService.getUser(orgId, id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public AppUserResponse updateUser(@PathVariable UUID orgId, @PathVariable UUID id, @RequestBody UpdateUserRequest request) {
        var user = userProvisioningService.updateUser(
                orgId, id, request.displayName(), request.role(), request.clientId(), request.status());
        return AppUserResponse.from(user);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public ResponseEntity<Void> deactivateUser(@PathVariable UUID orgId, @PathVariable UUID id) {
        userProvisioningService.deactivateUser(orgId, id);
        return ResponseEntity.noContent().build();
    }
}
