package com.example.awinplayground.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyRevenuePointDto(LocalDate date, BigDecimal revenue) {
}
