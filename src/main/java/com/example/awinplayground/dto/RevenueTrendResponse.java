package com.example.awinplayground.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Payload for the revenue trend chart: a daily series for the selected period plus the
 * comparison period's series. Days without revenue are zero-filled so both series cover
 * their full calendar range.
 */
public record RevenueTrendResponse(
        PeriodDto period,
        DateRangeDto comparisonPeriod,
        BigDecimal totalRevenue,
        String currency,
        BigDecimal changePercent,
        List<DailyRevenuePointDto> current,
        List<DailyRevenuePointDto> comparison) {
}
