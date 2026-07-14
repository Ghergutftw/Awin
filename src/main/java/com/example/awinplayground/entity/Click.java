package com.example.awinplayground.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** A tracked affiliate click that landed on the merchant's site. */
@Entity
@Table(name = "clicks",
        indexes = @Index(name = "idx_clicks_merchant_occurred",
                columnList = "merchant_id, occurred_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Click {

    /** Sequence-generated (not IDENTITY) so Hibernate can batch inserts when seeding. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "clicks_seq")
    @SequenceGenerator(name = "clicks_seq", sequenceName = "clicks_seq", allocationSize = 50)
    private Long id;

    @Column(name = "merchant_id", nullable = false)
    private Long merchantId;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    public Click(Long merchantId, Instant occurredAt) {
        this.merchantId = merchantId;
        this.occurredAt = occurredAt;
    }
}
