package com.meridian.performance.web;

import com.meridian.performance.security.CurrentOrgResolver;
import com.meridian.performance.service.ReviewService;
import com.meridian.performance.web.dto.ReviewDtos.CreateReviewRequest;
import com.meridian.performance.web.dto.ReviewDtos.ReviewResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/performance/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final CurrentOrgResolver currentOrgResolver;

    public ReviewController(ReviewService reviewService, CurrentOrgResolver currentOrgResolver) {
        this.reviewService = reviewService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public ResponseEntity<ReviewResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateReviewRequest request) {
        var review = reviewService.createReview(currentOrgResolver.resolve(jwt), request.associateId(), request.clientId(),
                request.cycle(), request.rating(), request.peerScore(), request.managerScore(), request.clientNps(),
                request.selfScore(), request.calibrationBand(), request.pipRequired() != null && request.pipRequired(),
                request.reviewPeriodStart(), request.reviewPeriodEnd(), request.comments());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReviewResponse.from(review));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public List<ReviewResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return reviewService.listReviews(currentOrgResolver.resolve(jwt)).stream().map(ReviewResponse::from).toList();
    }
}
