package edu.mcbu.srr.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReservationDailyAvailabilityTest {

    @ParameterizedTest(name = "accepts an in-hours reservation on {1}")
    @CsvSource({
            "2026-12-05, Saturday",
            "2026-12-06, Sunday",
            "2026-10-29, Republic Day in Turkey"
    })
    void acceptsReservationsWithinOpeningHoursOnWeekendsAndPublicHolidays(
            LocalDate date, String dayDescription) {
        LocalDateTime start = date.atTime(10, 0);
        LocalDateTime end = date.atTime(11, 0);

        Reservation reservation = new Reservation(start, end);

        assertEquals(start, reservation.getStart(), dayDescription);
        assertEquals(end, reservation.getEnd(), dayDescription);
    }
}
