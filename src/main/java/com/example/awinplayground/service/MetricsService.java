package com.example.awinplayground.service;

import com.example.awinplayground.common.DateRange;
import com.example.awinplayground.common.MetricType;
import com.example.awinplayground.common.Period;
import com.example.awinplayground.dto.DailyRevenuePointDto;
import com.example.awinplayground.dto.DateRangeDto;
import com.example.awinplayground.dto.MetricResponse;
import com.example.awinplayground.dto.PeriodDto;
import com.example.awinplayground.dto.RevenueTrendResponse;
import com.example.awinplayground.repository.ClickRepository;
import com.example.awinplayground.repository.DailyRevenueView;
import com.example.awinplayground.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MetricsService {

    private static final String CURRENCY = "GBP";
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final TransactionRepository transactionRepository;
    private final ClickRepository clickRepository;
    private final MerchantService merchantService;
    private final Clock clock;

    /** One KPI card: current value plus % change vs. the comparison period. */
    public MetricResponse metric(Long merchantId, MetricType metricType, Period period) {
        merchantService.ensureExists(merchantId);
        DateRange current = period.resolve(clock);
        DateRange comparison = period.resolveComparison(current);

        BigDecimal value = metricValue(merchantId, metricType, current);
        BigDecimal baseline = metricValue(merchantId, metricType, comparison);

        return new MetricResponse(
                metricType,
                PeriodDto.of(period, current),
                DateRangeDto.of(comparison),
                value,
                metricType == MetricType.REVENUE ? CURRENCY : null,
                changePercent(value, baseline));
    }

    private BigDecimal metricValue(Long merchantId, MetricType metricType, DateRange range) {
        return switch (metricType) {
            case REVENUE -> sumRevenue(merchantId, range);
            case TRANSACTIONS -> BigDecimal.valueOf(countTransactions(merchantId, range));
            case CLICKS -> BigDecimal.valueOf(countClicks(merchantId, range));
        };
    }

    public RevenueTrendResponse revenueTrend(Long merchantId, Period period) {
        merchantService.ensureExists(merchantId);
        DateRange current = period.resolve(clock);
        DateRange comparison = period.resolveComparison(current);

        BigDecimal total = sumRevenue(merchantId, current);
        BigDecimal totalBefore = sumRevenue(merchantId, comparison);

        return new RevenueTrendResponse(
                PeriodDto.of(period, current),
                DateRangeDto.of(comparison),
                total,
                CURRENCY,
                changePercent(total, totalBefore),
                dailySeries(merchantId, current),
                dailySeries(merchantId, comparison));
    }

    /** Daily revenue over the range, with days lacking transactions zero-filled. */
    private List<DailyRevenuePointDto> dailySeries(Long merchantId, DateRange range) {
        Map<LocalDate, BigDecimal> revenueByDay = transactionRepository
                .sumAmountPerDay(merchantId, range.startInstant(), range.endInstantExclusive())
                .stream()
                .collect(Collectors.toMap(DailyRevenueView::getDay, DailyRevenueView::getRevenue));

        return range.from().datesUntil(range.to().plusDays(1))
                .map(day -> new DailyRevenuePointDto(
                        day, toMoney(revenueByDay.getOrDefault(day, BigDecimal.ZERO))))
                .toList();
    }

    private BigDecimal sumRevenue(Long merchantId, DateRange range) {
        return toMoney(transactionRepository.sumAmount(
                merchantId, range.startInstant(), range.endInstantExclusive()));
    }

    private long countTransactions(Long merchantId, DateRange range) {
        return transactionRepository.countByMerchantIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
                merchantId, range.startInstant(), range.endInstantExclusive());
    }

    private long countClicks(Long merchantId, DateRange range) {
        return clickRepository.countByMerchantIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
                merchantId, range.startInstant(), range.endInstantExclusive());
    }

    private static BigDecimal toMoney(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** Percentage change vs. the comparison value; null when the baseline is zero. */
    private static BigDecimal changePercent(BigDecimal current, BigDecimal previous) {
        if (previous.signum() == 0) {
            return null;
        }
        return current.subtract(previous)
                .multiply(HUNDRED)
                .divide(previous, 2, RoundingMode.HALF_UP);
    }
}
