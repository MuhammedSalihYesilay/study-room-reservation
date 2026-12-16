package edu.mcbu.srr.domain;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * SRR-31 / SR-21: a user who already has an active reservation that has not ended
 * yet cannot make another reservation (client feedback 2026-12-15, CR-2).
 * <p>
 * The caller passes the end times of the user's <em>active</em> reservations only,
 * so a cancelled reservation does not count. The check is called before a
 * {@link Reservation} is created, so a rejected request never creates a reservation.
 * The time of the request is read from the given {@link Clock}, so tests can use a
 * fixed clock.
 */
public final class ActiveReservationLimitRule {

    private final Clock clock;

    public ActiveReservationLimitRule(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void requireNoUnfinishedReservation(Iterable<LocalDateTime> activeReservationEnds) {
        LocalDateTime now = LocalDateTime.now(clock);
        for (LocalDateTime end : activeReservationEnds) {
            if (end.isAfter(now)) {
                throw new IllegalArgumentException("The user already has an active reservation until " + end);
            }
        }
    }
}
