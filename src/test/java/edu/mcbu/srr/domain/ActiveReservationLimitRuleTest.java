package edu.mcbu.srr.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * SRR-31 / SR-21: one active reservation per user at a time (CR-2, client feedback 2026-12-15).
 * The request is made on 17 December 2026 at 10:00 in Istanbul; the lists are the end
 * times of the same user's active reservations (cancelled ones are never passed in).
 * The administrator case is not tested yet: Q15 is open.
 */
class ActiveReservationLimitRuleTest {

    private static final ZonedDateTime REQUEST_TIME =
            LocalDateTime.of(2026, 12, 17, 10, 0).atZone(ZoneId.of("Europe/Istanbul"));
    private static final Clock REQUEST_CLOCK =
            Clock.fixed(REQUEST_TIME.toInstant(), REQUEST_TIME.getZone());

    private final ActiveReservationLimitRule rule = new ActiveReservationLimitRule(REQUEST_CLOCK);

    @Test
    @DisplayName("Rejected: the user's reservation 09:00–11:00 is still running at 10:00")
    void rejectsWhileAReservationIsRunning() {
        assertThrows(IllegalArgumentException.class,
                () -> rule.requireNoUnfinishedReservation(List.of(at(17, 11, 0))));
    }

    @Test
    @DisplayName("Rejected: the user already has a later reservation (18 Dec 14:00–15:00)")
    void rejectsWhenALaterReservationExists() {
        assertThrows(IllegalArgumentException.class,
                () -> rule.requireNoUnfinishedReservation(List.of(at(18, 15, 0))));
    }

    @Test
    @DisplayName("Accepted: the user's only reservation ended at 09:00")
    void acceptsWhenTheReservationHasEnded() {
        assertDoesNotThrow(() -> rule.requireNoUnfinishedReservation(List.of(at(17, 9, 0))));
    }

    @Test
    @DisplayName("Accepted: a reservation that ends exactly at the request time (10:00) has ended")
    void acceptsWhenTheReservationEndsAtTheRequestTime() {
        assertDoesNotThrow(() -> rule.requireNoUnfinishedReservation(List.of(at(17, 10, 0))));
    }

    @Test
    @DisplayName("Accepted: the user has no active reservation")
    void acceptsWhenTheUserHasNoActiveReservation() {
        assertDoesNotThrow(() -> rule.requireNoUnfinishedReservation(List.of()));
    }

    private static LocalDateTime at(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute);
    }
}
