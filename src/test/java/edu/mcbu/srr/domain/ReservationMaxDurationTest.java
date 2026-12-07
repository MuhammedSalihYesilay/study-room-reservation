package edu.mcbu.srr.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * SRR-8 (SR-3): a reservation longer than 4 hours is rejected and no
 * reservation is created; exactly 4 hours is allowed.
 * Source: client interview 2026-11-25, section 3.2; confirmed 2026-12-03.
 */
class ReservationMaxDurationTest {

    private static final LocalDateTime DAY = LocalDateTime.of(2026, 12, 10, 0, 0);

    @Test
    @DisplayName("10:00-14:00 (exactly 4 hours) is accepted")
    void acceptsReservationOfExactlyFourHours() {
        LocalDateTime start = DAY.withHour(10);
        LocalDateTime end = DAY.withHour(14);

        Reservation reservation = new Reservation(start, end);

        assertEquals(start, reservation.getStart());
        assertEquals(end, reservation.getEnd());
    }

    @Test
    @DisplayName("10:00-14:30 (longer than 4 hours) is rejected and no reservation is created")
    void rejectsReservationLongerThanFourHours() {
        LocalDateTime start = DAY.withHour(10);
        LocalDateTime end = DAY.withHour(14).withMinute(30);

        assertThrows(IllegalArgumentException.class, () -> new Reservation(start, end));
    }
}
