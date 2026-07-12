package com.meridian.pipeline.web;

import com.meridian.pipeline.domain.Interview;
import com.meridian.pipeline.security.CurrentOrgResolver;
import com.meridian.pipeline.service.InterviewService;
import com.meridian.pipeline.web.dto.InterviewDtos.InterviewResponse;
import com.meridian.pipeline.web.util.CsvUtil;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@RestController
@RequestMapping("/api/pipeline/reports")
public class ReportsController {

    private final InterviewService interviewService;
    private final CurrentOrgResolver currentOrgResolver;

    public ReportsController(InterviewService interviewService, CurrentOrgResolver currentOrgResolver) {
        this.interviewService = interviewService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @GetMapping("/interviews")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public ResponseEntity<?> reportInterviews(@AuthenticationPrincipal Jwt jwt,
                                               @RequestParam(defaultValue = "json") String format,
                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<Interview> interviews = interviewService.reportInterviews(currentOrgResolver.resolve(jwt),
                from == null ? null : from.atStartOfDay(ZoneOffset.UTC).toInstant(),
                to == null ? null : to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant());

        if ("csv".equals(format)) {
            List<String> headers = List.of("id", "applicationId", "round", "panelistId", "scheduledAt",
                    "durationMinutes", "status", "scorecardNotes", "candidateNps", "createdAt");
            List<List<String>> rows = interviews.stream().map(i -> List.of(
                    i.getId().toString(), i.getApplicationId().toString(), String.valueOf(i.getRound()),
                    i.getPanelistId().toString(), i.getScheduledAt() == null ? "" : i.getScheduledAt().toString(),
                    String.valueOf(i.getDurationMinutes()), i.getStatus().name(),
                    i.getScorecardNotes() == null ? "" : i.getScorecardNotes(),
                    i.getCandidateNps() == null ? "" : String.valueOf(i.getCandidateNps()),
                    i.getCreatedAt().toString()
            )).toList();
            String csv = CsvUtil.toCsv(headers, rows);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"meridian-interviews-report.csv\"")
                    .body(csv);
        }

        return ResponseEntity.ok(interviews.stream().map(InterviewResponse::from).toList());
    }
}
