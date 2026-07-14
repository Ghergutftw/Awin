package com.example.awinplayground.controller;

import com.example.awinplayground.common.MetricType;
import com.example.awinplayground.common.Period;
import com.example.awinplayground.dto.MetricResponse;
import com.example.awinplayground.dto.RevenueTrendResponse;
import com.example.awinplayground.service.MetricsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/merchants/{merchantId}/metrics")
@RequiredArgsConstructor
@Tag(name = "Metrics", description = "KPI cards and revenue trend chart")
public class MetricsController {

    private final MetricsService metricsService;

    @GetMapping("/{metric}")
    @Operation(summary = "One KPI (revenue, transactions or clicks) for a period, "
            + "with % change vs. the previous equivalent period. "
            + "Each dashboard card queries its own metric with its own period.")
    public MetricResponse metric(
            @PathVariable Long merchantId,
            @PathVariable MetricType metric,
            @RequestParam(defaultValue = "LAST_90_DAYS") Period period) {
        return metricsService.metric(merchantId, metric, period);
    }

    @GetMapping("/revenue-trend")
    @Operation(summary = "Daily revenue series for a period plus the comparison period's series")
    public RevenueTrendResponse revenueTrend(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "LAST_MONTH") Period period) {
        return metricsService.revenueTrend(merchantId, period);
    }
}
