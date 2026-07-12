package com.meridian.performance.web;

import com.meridian.performance.security.CurrentOrgResolver;
import com.meridian.performance.service.RecognitionService;
import com.meridian.performance.web.dto.RecognitionDtos.CreateRecognitionRequest;
import com.meridian.performance.web.dto.RecognitionDtos.RecognitionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/performance/recognitions")
public class RecognitionController {

    private final RecognitionService recognitionService;
    private final CurrentOrgResolver currentOrgResolver;

    public RecognitionController(RecognitionService recognitionService, CurrentOrgResolver currentOrgResolver) {
        this.recognitionService = recognitionService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public ResponseEntity<RecognitionResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateRecognitionRequest request) {
        var recognition = recognitionService.createRecognition(currentOrgResolver.resolve(jwt), request.giverId(),
                request.receiverId(), request.associateId(), request.message(), request.points());
        return ResponseEntity.status(HttpStatus.CREATED).body(RecognitionResponse.from(recognition));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public List<RecognitionResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return recognitionService.listRecognitions(currentOrgResolver.resolve(jwt)).stream().map(RecognitionResponse::from).toList();
    }
}
