package com.example.awinplayground.dto;

import com.example.awinplayground.common.MetricType;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

/**
 * Payload for one KPI card. Counts are whole numbers; currency is only present for REVENUE.
 * changePercent is null when the comparison baseline is zero (undefined change).
 */
public record MetricResponse(
        MetricType metric,
        PeriodDto period,
        DateRangeDto comparisonPeriod,
        BigDecimal value,
        @JsonInclude(JsonInclude.Include.NON_NULL) String currency,
        BigDecimal changePercent) {
}
