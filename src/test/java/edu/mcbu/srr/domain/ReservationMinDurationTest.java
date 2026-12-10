package edu.mcbu.srr.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * SRR-14 (SR-4): a reservation shorter than 1 hour is rejected and no
 * reservation is created; exactly 1 hour is allowed.
 * Source: client feedback session 2026-12-03, section 4.
 */
class ReservationMinDurationTest {

    private static final LocalDateTime DAY = LocalDateTime.of(2026, 12, 10, 0, 0);

    @Test
    @DisplayName("10:00-11:00 (exactly 1 hour) is accepted")
    void acceptsReservationOfExactlyOneHour() {
        LocalDateTime start = DAY.withHour(10);
        LocalDateTime end = DAY.withHour(11);

        Reservation reservation = new Reservation(start, end);

        assertEquals(start, reservation.getStart());
        assertEquals(end, reservation.getEnd());
    }

    @Test
    @DisplayName("10:00-10:30 (shorter than 1 hour) is rejected and no reservation is created")
    void rejectsReservationShorterThanOneHour() {
        LocalDateTime start = DAY.withHour(10);
        LocalDateTime end = DAY.withHour(10).withMinute(30);

        assertThrows(IllegalArgumentException.class, () -> new Reservation(start, end));
    }
}
