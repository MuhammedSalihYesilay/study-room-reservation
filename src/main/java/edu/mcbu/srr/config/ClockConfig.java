package edu.mcbu.srr.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SRR-11: application clock in the Europe/Istanbul time zone.
 * <p>
 * The container runs in UTC, so time-based rules must not use the system default zone.
 * No rule uses this bean yet.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Europe/Istanbul"));
    }
}
