package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.ActionItemService;
import com.meridian.htd.web.dto.ActionItemDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class ActionItemController {

    private final ActionItemService actionItemService;
    private final CurrentOrgResolver currentOrgResolver;

    public ActionItemController(ActionItemService actionItemService, CurrentOrgResolver currentOrgResolver) {
        this.actionItemService = actionItemService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping("/api/htd/retrospectives/{retrospectiveId}/action-items")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','MENTOR')")
    public ResponseEntity<ActionItemResponse> create(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID retrospectiveId,
                                                      @Valid @RequestBody CreateActionItemRequest request) {
        var item = actionItemService.createItem(currentOrgResolver.resolve(jwt), retrospectiveId,
                request.description(), request.ownerId(), request.dueDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(ActionItemResponse.from(item));
    }

    @GetMapping("/api/htd/retrospectives/{retrospectiveId}/action-items")
    public List<ActionItemResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID retrospectiveId) {
        return actionItemService.listByRetrospective(currentOrgResolver.resolve(jwt), retrospectiveId).stream()
                .map(ActionItemResponse::from).toList();
    }

    @PatchMapping("/api/htd/action-items/{id}/status")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','MENTOR')")
    public ActionItemResponse updateStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                            @Valid @RequestBody UpdateActionItemStatusRequest request) {
        return ActionItemResponse.from(actionItemService.updateStatus(currentOrgResolver.resolve(jwt), id, request.status()));
    }
}
