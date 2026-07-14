package com.example.awinplayground.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Projection for revenue grouped by day (see {@link TransactionRepository#sumAmountPerDay}). */
public interface DailyRevenueView {

    LocalDate getDay();

    BigDecimal getRevenue();
}
