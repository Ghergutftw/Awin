package com.example.awinplayground.dto;

import com.example.awinplayground.common.DateRange;
import java.time.LocalDate;

public record DateRangeDto(LocalDate from, LocalDate to) {

    public static DateRangeDto of(DateRange range) {
        return new DateRangeDto(range.from(), range.to());
    }
}
