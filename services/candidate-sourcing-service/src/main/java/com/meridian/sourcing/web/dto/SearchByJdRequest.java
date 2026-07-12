package com.meridian.sourcing.web.dto;

import jakarta.validation.constraints.NotBlank;

public record SearchByJdRequest(@NotBlank String jdText, Integer limit) {
}
