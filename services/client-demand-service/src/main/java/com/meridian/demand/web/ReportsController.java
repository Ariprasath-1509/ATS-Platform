package com.meridian.demand.web;

import com.meridian.demand.repository.DemandStatusCount;
import com.meridian.demand.security.CurrentOrgResolver;
import com.meridian.demand.service.ClientDemandService;
import com.meridian.demand.web.util.CsvUtil;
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

import java.util.List;

@RestController
@RequestMapping("/api/demand/reports")
public class ReportsController {

    private final ClientDemandService clientDemandService;
    private final CurrentOrgResolver currentOrgResolver;

    public ReportsController(ClientDemandService clientDemandService, CurrentOrgResolver currentOrgResolver) {
        this.clientDemandService = clientDemandService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @GetMapping("/requirement-status")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public ResponseEntity<?> reportRequirementStatus(@AuthenticationPrincipal Jwt jwt,
                                                       @RequestParam(defaultValue = "json") String format) {
        List<DemandStatusCount> counts = clientDemandService.reportRequirementStatus(currentOrgResolver.resolve(jwt));

        if ("csv".equals(format)) {
            List<List<String>> rows = counts.stream()
                    .map(c -> List.of(c.getStatus(), String.valueOf(c.getTotal())))
                    .toList();
            String csv = CsvUtil.toCsv(List.of("status", "count"), rows);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"meridian-requirement-status-report.csv\"")
                    .body(csv);
        }

        return ResponseEntity.ok(counts.stream()
                .map(c -> new StatusCount(c.getStatus(), c.getTotal()))
                .toList());
    }

    private record StatusCount(String status, long count) {
    }
}
