package com.example.awinplayground.seed;

import com.example.awinplayground.entity.Click;
import com.example.awinplayground.entity.Merchant;
import com.example.awinplayground.entity.TodoItem;
import com.example.awinplayground.entity.TodoType;
import com.example.awinplayground.entity.Transaction;
import com.example.awinplayground.repository.ClickRepository;
import com.example.awinplayground.repository.MerchantRepository;
import com.example.awinplayground.repository.TodoItemRepository;
import com.example.awinplayground.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.DoubleUnaryOperator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Populates the database with deterministic demo data on first start (no-op when data exists).
 * Merchant 1001 has declining activity so the KPI cards show negative changes like the
 * assignment screenshot; merchant 1002 is growing, for contrast.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements ApplicationRunner {

    private static final int BASE_TRANSACTIONS_PER_DAY = 8;
    private static final int BASE_CLICKS_PER_DAY = 30;

    private final MerchantRepository merchantRepository;
    private final TransactionRepository transactionRepository;
    private final ClickRepository clickRepository;
    private final TodoItemRepository todoItemRepository;
    private final Clock clock;

    @Override
    public void run(ApplicationArguments args) {
        if (merchantRepository.count() > 0) {
            log.info("Database already seeded, skipping");
            return;
        }

        LocalDate today = LocalDate.now(clock);
        // Two full calendar years of history so LAST_YEAR has a comparison baseline.
        LocalDate start = today.minusYears(2).withDayOfYear(1);

        // Activity profile over t in [0,1] (start -> today): 1001 collapses in the last stretch,
        // 1002 grows steadily.
        seedMerchant(1001L, "Example Merchant", start, today, new Random(42),
                t -> t < 0.8 ? 1.0 : 1.0 - (t - 0.8) / 0.2 * 0.85);
        seedMerchant(1002L, "Demo Merchant", start, today, new Random(43),
                t -> 0.3 + 0.9 * t);

        todoItemRepository.saveAll(List.of(
                new TodoItem(1001L, TodoType.EXPIRED_OFFERS, 246),
                new TodoItem(1001L, TodoType.PRODUCT_CATEGORIES, 1031),
                new TodoItem(1001L, TodoType.COMMISSIONS, 14),
                new TodoItem(1001L, TodoType.APPLICATIONS, 1189),
                new TodoItem(1002L, TodoType.EXPIRED_OFFERS, 12),
                new TodoItem(1002L, TodoType.COMMISSIONS, 3),
                new TodoItem(1002L, TodoType.APPLICATIONS, 45)));

        log.info("Seeded {} merchants, {} transactions, {} clicks, {} to-do items",
                merchantRepository.count(), transactionRepository.count(),
                clickRepository.count(), todoItemRepository.count());
    }

    private void seedMerchant(Long id, String name, LocalDate start, LocalDate end,
                              Random random, DoubleUnaryOperator activityProfile) {
        merchantRepository.save(new Merchant(id, name));

        List<Transaction> transactions = new ArrayList<>();
        List<Click> clicks = new ArrayList<>();
        long totalDays = ChronoUnit.DAYS.between(start, end) + 1;

        for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
            double t = (double) ChronoUnit.DAYS.between(start, day) / (totalDays - 1);
            // Mild yearly seasonality on top of the merchant's long-term activity profile.
            double seasonality = 1.0 + 0.3 * Math.sin(2 * Math.PI * day.getDayOfYear() / 365.0);
            double activity = activityProfile.applyAsDouble(t) * seasonality;

            int transactionCount = randomCount(random, BASE_TRANSACTIONS_PER_DAY * activity);
            for (int i = 0; i < transactionCount; i++) {
                BigDecimal amount = BigDecimal.valueOf(5 + random.nextDouble() * 95)
                        .setScale(2, RoundingMode.HALF_UP);
                transactions.add(new Transaction(id, amount, randomInstantWithin(day, random)));
            }

            int clickCount = randomCount(random, BASE_CLICKS_PER_DAY * activity);
            for (int i = 0; i < clickCount; i++) {
                clicks.add(new Click(id, randomInstantWithin(day, random)));
            }
        }

        transactionRepository.saveAll(transactions);
        clickRepository.saveAll(clicks);
    }

    /** Random count around the mean (between 60% and 140% of it). */
    private static int randomCount(Random random, double mean) {
        return (int) Math.round(mean * (0.6 + 0.8 * random.nextDouble()));
    }

    private static Instant randomInstantWithin(LocalDate day, Random random) {
        return day.atStartOfDay(ZoneOffset.UTC).toInstant()
                .plusSeconds(random.nextInt(86_400));
    }
}
