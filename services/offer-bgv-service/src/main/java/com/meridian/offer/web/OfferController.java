package com.meridian.offer.web;

import com.meridian.offer.security.CurrentOrgResolver;
import com.meridian.offer.service.OfferService;
import com.meridian.offer.web.dto.OfferDtos.*;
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
@RequestMapping("/api/offer/offers")
public class OfferController {

    private final OfferService offerService;
    private final CurrentOrgResolver currentOrgResolver;

    public OfferController(OfferService offerService, CurrentOrgResolver currentOrgResolver) {
        this.offerService = offerService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','HIRING_MANAGER')")
    public ResponseEntity<OfferResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateOfferRequest request) {
        var offer = offerService.createOffer(currentOrgResolver.resolve(jwt), request.applicationId(), request.candidateId(),
                request.ctcFixed(), request.ctcVariable(), request.bandMin(), request.bandMax(), request.createdById());
        return ResponseEntity.status(HttpStatus.CREATED).body(OfferResponse.from(offer));
    }

    @PatchMapping("/{id}/accept")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','HIRING_MANAGER')")
    public OfferResponse accept(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return OfferResponse.from(offerService.accept(currentOrgResolver.resolve(jwt), id));
    }

    @PatchMapping("/{id}/decline")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','HIRING_MANAGER')")
    public OfferResponse decline(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return OfferResponse.from(offerService.decline(currentOrgResolver.resolve(jwt), id));
    }

    @GetMapping
    public List<OfferResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return offerService.listOffers(currentOrgResolver.resolve(jwt)).stream().map(OfferResponse::from).toList();
    }

    @GetMapping("/{id}")
    public OfferResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return OfferResponse.from(offerService.getOffer(currentOrgResolver.resolve(jwt), id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','HIRING_MANAGER')")
    public OfferResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateOfferRequest request) {
        var offer = offerService.updateOffer(currentOrgResolver.resolve(jwt), id,
                request.ctcFixed(), request.ctcVariable(), request.bandMin(), request.bandMax(), request.approverId());
        return OfferResponse.from(offer);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        offerService.deleteOffer(currentOrgResolver.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }
}
