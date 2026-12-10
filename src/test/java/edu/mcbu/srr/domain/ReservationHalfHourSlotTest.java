package edu.mcbu.srr.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * SRR-18 / SR-18: a reservation starts and ends on a full or half hour (30-minute slots).
 * Source: client review of the requirements table, 2026-12-03 (CR-1203).
 * <p>
 * Every example is 1 to 4 hours long and inside 08:00–23:00, so only the slot rule
 * can reject it (SR-2, SR-3 and SR-4 hold for all of them).
 */
class ReservationHalfHourSlotTest {

    private static final LocalDate BOOKING_DATE = LocalDate.of(2026, 12, 14);

    @Test
    @DisplayName("11:17–12:17 is rejected: start and end are not on a full or half hour")
    void rejectsStartAndEndOffTheSlotGrid() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reservation(at(11, 17), at(12, 17)));
    }

    @Test
    @DisplayName("11:15–12:30 is rejected: only the start is off the slot grid")
    void rejectsStartOffTheSlotGrid() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reservation(at(11, 15), at(12, 30)));
    }

    @Test
    @DisplayName("11:00–12:15 is rejected: only the end is off the slot grid")
    void rejectsEndOffTheSlotGrid() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reservation(at(11, 0), at(12, 15)));
    }

    @Test
    @DisplayName("11:00–12:00:30 is rejected: a few seconds past the half hour still counts as off the grid")
    void rejectsEndWithSecondsPastTheSlot() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reservation(at(11, 0), at(12, 0).plusSeconds(30)));
    }

    @Test
    @DisplayName("11:00–12:30 is accepted: full hour to half hour")
    void acceptsFullHourToHalfHour() {
        assertDoesNotThrow(() -> new Reservation(at(11, 0), at(12, 30)));
    }

    @Test
    @DisplayName("11:30–12:30 is accepted: half hour to half hour")
    void acceptsHalfHourToHalfHour() {
        assertDoesNotThrow(() -> new Reservation(at(11, 30), at(12, 30)));
    }

    private static LocalDateTime at(int hour, int minute) {
        return BOOKING_DATE.atTime(hour, minute);
    }
}
