package com.meridian.sourcing.web.dto;

public record UpdateCandidateRequest(
        String firstName,
        String lastName,
        String phone,
        String resumeText,
        String location
) {
}
