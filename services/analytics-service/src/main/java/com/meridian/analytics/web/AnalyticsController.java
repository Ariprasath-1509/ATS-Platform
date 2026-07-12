package com.meridian.analytics.web;

import com.meridian.analytics.repository.EventTypeTotal;
import com.meridian.analytics.security.CurrentOrgResolver;
import com.meridian.analytics.service.EventCountService;
import com.meridian.analytics.service.HireQualityService;
import com.meridian.analytics.web.dto.CostPerHireResponse;
import com.meridian.analytics.web.dto.EventTypeCount;
import com.meridian.analytics.web.dto.FunnelStage;
import com.meridian.analytics.web.dto.HireQualityBand;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class AnalyticsController {

    /** Pipeline order — see Phase 3c plan for why these five and no others. */
    private static final Map<String, String> FUNNEL_STAGES = new LinkedHashMap<>();

    static {
        FUNNEL_STAGES.put("candidate-created", "Sourced");
        FUNNEL_STAGES.put("application-created", "Applied");
        FUNNEL_STAGES.put("interview-completed", "Interviewed");
        FUNNEL_STAGES.put("offer-accepted", "Offered");
        FUNNEL_STAGES.put("resource-deployed", "Deployed");
    }

    private final EventCountService eventCountService;
    private final HireQualityService hireQualityService;
    private final CurrentOrgResolver currentOrgResolver;

    public AnalyticsController(EventCountService eventCountService, HireQualityService hireQualityService,
                                CurrentOrgResolver currentOrgResolver) {
        this.eventCountService = eventCountService;
        this.hireQualityService = hireQualityService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @GetMapping("/api/analytics/summary")
    public List<EventTypeCount> summary(@AuthenticationPrincipal Jwt jwt,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate resolvedTo = to != null ? to : LocalDate.now();
        LocalDate resolvedFrom = from != null ? from : resolvedTo.minusDays(30);

        return eventCountService.summarize(currentOrgResolver.resolve(jwt), resolvedFrom, resolvedTo).stream()
                .map(t -> new EventTypeCount(t.getEventType(), t.getTotal()))
                .toList();
    }

    @GetMapping("/api/analytics/funnel")
    public List<FunnelStage> funnel(@AuthenticationPrincipal Jwt jwt,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate resolvedTo = to != null ? to : LocalDate.now();
        LocalDate resolvedFrom = from != null ? from : resolvedTo.minusDays(30);

        Map<String, Long> totalsByEventType = eventCountService.summarize(currentOrgResolver.resolve(jwt), resolvedFrom, resolvedTo).stream()
                .collect(Collectors.toMap(EventTypeTotal::getEventType, EventTypeTotal::getTotal));

        return FUNNEL_STAGES.entrySet().stream()
                .map(e -> new FunnelStage(e.getValue(), e.getKey(), totalsByEventType.getOrDefault(e.getKey(), 0L)))
                .toList();
    }

    @GetMapping("/api/analytics/hire-quality")
    public List<HireQualityBand> hireQuality(@AuthenticationPrincipal Jwt jwt) {
        return hireQualityService.hireQualityForecast(currentOrgResolver.resolve(jwt)).entrySet().stream()
                .map(e -> new HireQualityBand(e.getKey(), e.getValue()))
                .toList();
    }

    @GetMapping("/api/analytics/cost-per-hire")
    public CostPerHireResponse costPerHire(@AuthenticationPrincipal Jwt jwt) {
        var result = hireQualityService.costPerHire(currentOrgResolver.resolve(jwt));
        return new CostPerHireResponse(result.averageCtcFixed(), result.sampleSize());
    }
}
