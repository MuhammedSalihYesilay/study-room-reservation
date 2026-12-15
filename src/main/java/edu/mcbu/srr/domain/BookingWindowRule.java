package edu.mcbu.srr.domain;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * SRR-15 / SR-5: a reservation cannot start in the past or more than 7 days after
 * the time of the request; a start exactly 7 days after the request is allowed
 * (client feedback 2026-12-03).
 * <p>
 * The check is called before a {@link Reservation} is created, so a rejected
 * request never creates a reservation. The time of the request is read from the
 * given {@link Clock}, so tests can use a fixed clock.
 */
public final class BookingWindowRule {

    private final Clock clock;

    public BookingWindowRule(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void requireWithinBookingWindow(LocalDateTime start) {
        LocalDateTime now = LocalDateTime.now(clock);
        if (start.isBefore(now)) {
            throw new IllegalArgumentException("A reservation cannot start in the past: " + start);
        }
        if (start.isAfter(now.plusDays(7))) {
            throw new IllegalArgumentException(
                    "A reservation cannot start more than 7 days ahead: " + start);
        }
    }
}
