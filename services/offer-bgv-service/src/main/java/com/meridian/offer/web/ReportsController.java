package com.meridian.offer.web;

import com.meridian.offer.domain.Offer;
import com.meridian.offer.security.CurrentOrgResolver;
import com.meridian.offer.service.OfferService;
import com.meridian.offer.web.dto.OfferDtos.OfferResponse;
import com.meridian.offer.web.util.CsvUtil;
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
@RequestMapping("/api/offer/reports")
public class ReportsController {

    private final OfferService offerService;
    private final CurrentOrgResolver currentOrgResolver;

    public ReportsController(OfferService offerService, CurrentOrgResolver currentOrgResolver) {
        this.offerService = offerService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @GetMapping("/offers")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public ResponseEntity<?> reportOffers(@AuthenticationPrincipal Jwt jwt,
                                           @RequestParam(defaultValue = "json") String format,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<Offer> offers = offerService.reportOffers(currentOrgResolver.resolve(jwt),
                from == null ? null : from.atStartOfDay(ZoneOffset.UTC).toInstant(),
                to == null ? null : to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant());

        if ("csv".equals(format)) {
            List<String> headers = List.of("id", "applicationId", "candidateId", "ctcFixed", "ctcVariable",
                    "bandMin", "bandMax", "compaRatio", "bandBreach", "status", "createdById", "createdAt");
            List<List<String>> rows = offers.stream().map(o -> List.of(
                    o.getId().toString(), o.getApplicationId().toString(), o.getCandidateId().toString(),
                    o.getCtcFixed().toString(), o.getCtcVariable() == null ? "" : o.getCtcVariable().toString(),
                    o.getBandMin().toString(), o.getBandMax().toString(), o.getCompaRatio().toString(),
                    String.valueOf(o.isBandBreach()), o.getStatus().name(), o.getCreatedById().toString(),
                    o.getCreatedAt().toString()
            )).toList();
            String csv = CsvUtil.toCsv(headers, rows);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"meridian-offers-report.csv\"")
                    .body(csv);
        }

        return ResponseEntity.ok(offers.stream().map(OfferResponse::from).toList());
    }
}
