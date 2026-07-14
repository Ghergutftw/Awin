package com.example.awinplayground.common;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Period presets offered by the dashboard's dropdowns. Rolling presets are windows ending
 * today (inclusive); LAST_MONTH / LAST_YEAR refer to the previous calendar month / year.
 */
public enum Period {
    LAST_DAY,
    LAST_7_DAYS,
    LAST_30_DAYS,
    LAST_60_DAYS,
    LAST_90_DAYS,
    LAST_MONTH,
    LAST_YEAR;

    public DateRange resolve(Clock clock) {
        LocalDate today = LocalDate.now(clock);
        return switch (this) {
            case LAST_DAY -> lastDays(today, 1);
            case LAST_7_DAYS -> lastDays(today, 7);
            case LAST_30_DAYS -> lastDays(today, 30);
            case LAST_60_DAYS -> lastDays(today, 60);
            case LAST_90_DAYS -> lastDays(today, 90);
            case LAST_MONTH -> {
                YearMonth previousMonth = YearMonth.from(today).minusMonths(1);
                yield new DateRange(previousMonth.atDay(1), previousMonth.atEndOfMonth());
            }
            case LAST_YEAR -> {
                int previousYear = today.getYear() - 1;
                yield new DateRange(LocalDate.of(previousYear, 1, 1), LocalDate.of(previousYear, 12, 31));
            }
        };
    }

    /**
     * The range the current one is compared against. Calendar presets compare against the
     * previous calendar unit (e.g. November vs December); rolling presets against the
     * preceding window of equal length.
     */
    public DateRange resolveComparison(DateRange current) {
        return switch (this) {
            case LAST_MONTH -> {
                YearMonth monthBefore = YearMonth.from(current.from()).minusMonths(1);
                yield new DateRange(monthBefore.atDay(1), monthBefore.atEndOfMonth());
            }
            case LAST_YEAR -> {
                int yearBefore = current.from().getYear() - 1;
                yield new DateRange(LocalDate.of(yearBefore, 1, 1), LocalDate.of(yearBefore, 12, 31));
            }
            default -> current.previous();
        };
    }

    private static DateRange lastDays(LocalDate today, int days) {
        return new DateRange(today.minusDays(days - 1L), today);
    }
}
