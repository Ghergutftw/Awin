package com.example.awinplayground.common;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/**
 * An inclusive range of calendar days. All timestamp conversions use UTC day boundaries.
 */
public record DateRange(LocalDate from, LocalDate to) {

    public DateRange {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from must not be after to");
        }
    }

    public long dayCount() {
        return ChronoUnit.DAYS.between(from, to) + 1;
    }

    /** The window of equal length immediately preceding this one. */
    public DateRange previous() {
        return new DateRange(from.minusDays(dayCount()), from.minusDays(1));
    }

    public Instant startInstant() {
        return from.atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    /** Exclusive upper bound, i.e. the first instant after this range. */
    public Instant endInstantExclusive() {
        return to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
