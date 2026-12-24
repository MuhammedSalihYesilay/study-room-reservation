package edu.mcbu.srr.domain;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * SRR-31 / SR-21: a user who already has an active reservation that has not ended
 * yet cannot make another reservation (client feedback 2026-12-15, CR-2).
 * <p>
 * The caller passes the end times of the user's <em>active</em> reservations only,
 * so a cancelled reservation does not count. {@code ReservationService.book} calls the
 * check before the reservation is saved, so a rejected request stores nothing.
 * The time of the request is read from the given {@link Clock}, so tests can use a
 * fixed clock.
 */
public final class ActiveReservationLimitRule {

    private final Clock clock;

    public ActiveReservationLimitRule(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void requireNoUnfinishedReservation(Iterable<LocalDateTime> activeReservationEnds) {
        LocalDateTime requestTime = LocalDateTime.now(clock);
        for (LocalDateTime end : activeReservationEnds) {
            if (hasNotEnded(end, requestTime)) {
                throw new IllegalArgumentException("Zaten aktif bir rezervasyonunuz var."
                        + " Yeni rezervasyon için bitmesini bekleyin veya iptal edin.");
            }
        }
    }

    /** A reservation that ends exactly at the request time has ended. */
    private static boolean hasNotEnded(LocalDateTime end, LocalDateTime requestTime) {
        return end.isAfter(requestTime);
    }
}
