package com.meridian.analytics.web.dto;

import java.math.BigDecimal;

public record CostPerHireResponse(BigDecimal averageCtcFixed, int sampleSize) {
}
