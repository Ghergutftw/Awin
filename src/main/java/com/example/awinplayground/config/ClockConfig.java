package com.example.awinplayground.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Injectable clock so date-dependent logic ("last 90 days") is deterministic and testable.
 * All reporting is done on UTC calendar days.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
