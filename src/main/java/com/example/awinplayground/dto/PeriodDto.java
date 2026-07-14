package com.example.awinplayground.dto;

import com.example.awinplayground.common.DateRange;
import com.example.awinplayground.common.Period;
import java.time.LocalDate;

/** The resolved reporting window, echoed back so the UI can display "Oct 14 - Jan 11 2026". */
public record PeriodDto(Period type, LocalDate from, LocalDate to) {

    public static PeriodDto of(Period type, DateRange range) {
        return new PeriodDto(type, range.from(), range.to());
    }
}
