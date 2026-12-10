package edu.mcbu.srr.domain;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReservationDailyAvailabilityTest {

    // Anchor the request before the holiday and weekend in the same booking window.
    // Pass this clock to the reservation workflow when advance-booking validation is added.
    private static final ZonedDateTime REQUEST_TIME =
            LocalDateTime.of(2026, 10, 28, 9, 0).atZone(ZoneId.of("Europe/Istanbul"));
    private static final Clock BOOKING_CLOCK =
            Clock.fixed(REQUEST_TIME.toInstant(), REQUEST_TIME.getZone());

    @ParameterizedTest(name = "accepts an in-hours reservation on {1}")
    @CsvSource({
            "3, Saturday",
            "4, Sunday",
            "1, Republic Day in Turkey"
    })
    void acceptsReservationsWithinOpeningHoursOnWeekendsAndPublicHolidays(
            int daysAfterRequest, String dayDescription) {
        LocalDateTime start = LocalDateTime.now(BOOKING_CLOCK)
                .toLocalDate().plusDays(daysAfterRequest).atTime(10, 0);
        LocalDateTime end = start.plusHours(1);

        Reservation reservation = new Reservation(start, end);

        assertEquals(start, reservation.getStart(), dayDescription);
        assertEquals(end, reservation.getEnd(), dayDescription);
    }
}
