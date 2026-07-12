package com.meridian.search.web;

import com.meridian.search.security.CurrentOrgResolver;
import com.meridian.search.service.CandidateSearchService;
import com.meridian.search.web.dto.CandidateSearchResult;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SearchController {

    private final CandidateSearchService candidateSearchService;
    private final CurrentOrgResolver currentOrgResolver;

    public SearchController(CandidateSearchService candidateSearchService, CurrentOrgResolver currentOrgResolver) {
        this.candidateSearchService = candidateSearchService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @GetMapping("/api/search/candidates")
    public List<CandidateSearchResult> searchCandidates(@AuthenticationPrincipal Jwt jwt,
                                                          @RequestParam(required = false) String q,
                                                          @RequestParam(required = false) String location,
                                                          @RequestParam(required = false) String status) {
        return candidateSearchService.search(currentOrgResolver.resolve(jwt), q, location, status);
    }
}
