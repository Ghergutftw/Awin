package com.example.awinplayground.repository;

import com.example.awinplayground.entity.Transaction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("""
            select coalesce(sum(t.amount), 0)
            from Transaction t
            where t.merchantId = :merchantId and t.occurredAt >= :from and t.occurredAt < :to
            """)
    BigDecimal sumAmount(@Param("merchantId") Long merchantId,
                         @Param("from") Instant from,
                         @Param("to") Instant to);

    long countByMerchantIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
            Long merchantId, Instant from, Instant to);

    /** Revenue bucketed per UTC calendar day; days without transactions are absent. */
    @Query(value = """
            select cast(t.occurred_at at time zone 'UTC' as date) as day,
                   sum(t.amount)                                  as revenue
            from transactions t
            where t.merchant_id = :merchantId and t.occurred_at >= :from and t.occurred_at < :to
            group by day
            order by day
            """, nativeQuery = true)
    List<DailyRevenueView> sumAmountPerDay(@Param("merchantId") Long merchantId,
                                           @Param("from") Instant from,
                                           @Param("to") Instant to);
}
