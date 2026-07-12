package com.meridian.sourcing.web.dto;

import java.util.List;

public record BulkCreateCandidatesResponse(List<CandidateResponse> succeeded, List<BulkFailure> failed) {
}
