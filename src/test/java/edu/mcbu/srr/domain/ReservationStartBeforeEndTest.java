package edu.mcbu.srr.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * SRR-9: a reservation whose start is not before its end is rejected
 * and no reservation is created.
 * Source: client interview 2026-11-25, section 3.1.
 */
class ReservationStartBeforeEndTest {

    private static final LocalDateTime DAY = LocalDateTime.of(2026, 12, 10, 0, 0);

    @Test
    @DisplayName("10:00-10:00 (start equal to end) is rejected and no reservation is created")
    void rejectsReservationWhenStartEqualsEnd() {
        LocalDateTime start = DAY.withHour(10);
        LocalDateTime end = DAY.withHour(10);

        assertThrows(IllegalArgumentException.class, () -> new Reservation(start, end));
    }

    @Test
    @DisplayName("11:00-10:00 (start after end) is rejected and no reservation is created")
    void rejectsReservationWhenStartIsAfterEnd() {
        LocalDateTime start = DAY.withHour(11);
        LocalDateTime end = DAY.withHour(10);

        assertThrows(IllegalArgumentException.class, () -> new Reservation(start, end));
    }
}
