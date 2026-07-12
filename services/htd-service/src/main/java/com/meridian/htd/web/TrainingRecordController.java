package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.TrainingRecordService;
import com.meridian.htd.web.dto.TrainingRecordDtos.*;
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
@RequestMapping("/api/htd/training-records")
public class TrainingRecordController {

    private final TrainingRecordService trainingRecordService;
    private final CurrentOrgResolver currentOrgResolver;

    public TrainingRecordController(TrainingRecordService trainingRecordService, CurrentOrgResolver currentOrgResolver) {
        this.trainingRecordService = trainingRecordService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','MENTOR')")
    public ResponseEntity<TrainingRecordResponse> record(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RecordTrainingRequest request) {
        var record = trainingRecordService.recordAttendance(currentOrgResolver.resolve(jwt), request.batchResourceId(),
                request.trainingDate(), request.topic(), request.attendanceStatus(), request.score());
        return ResponseEntity.status(HttpStatus.CREATED).body(TrainingRecordResponse.from(record));
    }

    @GetMapping
    public List<TrainingRecordResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID batchResourceId) {
        return trainingRecordService.listByBatchResource(currentOrgResolver.resolve(jwt), batchResourceId).stream()
                .map(TrainingRecordResponse::from).toList();
    }
}
