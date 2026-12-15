package edu.mcbu.srr.domain;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingWindowRuleTest {

    // The request is made on 15 December 2026 at 10:00 in Istanbul.
    private static final ZonedDateTime REQUEST_TIME =
            LocalDateTime.of(2026, 12, 15, 10, 0).atZone(ZoneId.of("Europe/Istanbul"));
    private static final Clock REQUEST_CLOCK =
            Clock.fixed(REQUEST_TIME.toInstant(), REQUEST_TIME.getZone());

    private final BookingWindowRule rule = new BookingWindowRule(REQUEST_CLOCK);

    @Test
    void rejectsStartInThePast() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 15, 9, 0);

        assertThrows(IllegalArgumentException.class,
                () -> rule.requireWithinBookingWindow(start));
    }

    @Test
    void acceptsStartOneDayAhead() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 16, 10, 0);

        assertDoesNotThrow(() -> rule.requireWithinBookingWindow(start));
    }

    @Test
    void acceptsStartExactlySevenDaysAhead() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 22, 10, 0);

        assertDoesNotThrow(() -> rule.requireWithinBookingWindow(start));
    }

    @Test
    void rejectsStartMoreThanSevenDaysAhead() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 22, 10, 30);

        assertThrows(IllegalArgumentException.class,
                () -> rule.requireWithinBookingWindow(start));
    }
}
