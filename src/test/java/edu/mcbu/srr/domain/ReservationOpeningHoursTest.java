package edu.mcbu.srr.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationOpeningHoursTest {

    private static final LocalDate BOOKING_DATE = LocalDate.of(2026, 12, 6);

    @Test
    void rejectsAReservationStartingBeforeOpeningTime() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reservation(at(7, 30), at(8, 30)));
    }

    @Test
    void rejectsAReservationEndingAfterClosingTime() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reservation(at(22, 30), at(23, 30)));
    }

    @Test
    void acceptsAReservationStartingAtOpeningTime() {
        assertDoesNotThrow(() -> new Reservation(at(8, 0), at(9, 0)));
    }

    @Test
    void acceptsAReservationEndingAtClosingTime() {
        assertDoesNotThrow(() -> new Reservation(at(22, 0), at(23, 0)));
    }

    @Test
    void rejectsAReservationSpanningClosedHoursOvernight() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Reservation(at(22, 0), at(9, 0).plusDays(1)));
        assertTrue(error.getMessage().contains("opening hours"), error::getMessage);
    }

    private static LocalDateTime at(int hour, int minute) {
        return BOOKING_DATE.atTime(hour, minute);
    }
}
