package com.example.awinplayground.repository;

import com.example.awinplayground.entity.Click;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClickRepository extends JpaRepository<Click, Long> {

    long countByMerchantIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
            Long merchantId, Instant from, Instant to);
}
