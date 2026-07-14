package com.example.awinplayground.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** A single sale attributed to a merchant. Amounts are GBP. */
@Entity
@Table(name = "transactions",
        indexes = @Index(name = "idx_transactions_merchant_occurred",
                columnList = "merchant_id, occurred_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {

    /** Sequence-generated (not IDENTITY) so Hibernate can batch inserts when seeding. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "transactions_seq")
    @SequenceGenerator(name = "transactions_seq", sequenceName = "transactions_seq", allocationSize = 50)
    private Long id;

    @Column(name = "merchant_id", nullable = false)
    private Long merchantId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    public Transaction(Long merchantId, BigDecimal amount, Instant occurredAt) {
        this.merchantId = merchantId;
        this.amount = amount;
        this.occurredAt = occurredAt;
    }
}
