package edu.mcbu.srr.domain;

import edu.mcbu.srr.domain.OverlapRule.TimeSlot;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * SRR-36 / SR-15: the free intervals of one room on one day, between the opening hours
 * of {@link Reservation} (08:00 and 23:00, SR-2), given the room's active reservations.
 * <p>
 * The caller passes only active reservations, so a cancelled reservation shows as free
 * (SR-8). Reservations of other days are ignored.
 */
public final class FreeSlotCalculator {

    public List<TimeSlot> freeSlots(LocalDate day, List<TimeSlot> activeReservations) {
        LocalDateTime opening = day.atTime(Reservation.OPENING_TIME);
        LocalDateTime closing = day.atTime(Reservation.CLOSING_TIME);

        List<TimeSlot> free = new ArrayList<>();
        LocalDateTime freeFrom = opening;
        for (TimeSlot reservation : reservationsWithin(opening, closing, activeReservations)) {
            if (reservation.start().isAfter(freeFrom)) {
                free.add(new TimeSlot(freeFrom, reservation.start()));
            }
            if (reservation.end().isAfter(freeFrom)) {
                freeFrom = reservation.end();
            }
        }
        if (freeFrom.isBefore(closing)) {
            free.add(new TimeSlot(freeFrom, closing));
        }
        return List.copyOf(free);
    }

    /** The reservations that touch the opening hours of the day, earliest start first. */
    private static List<TimeSlot> reservationsWithin(LocalDateTime opening, LocalDateTime closing,
            List<TimeSlot> reservations) {
        return reservations.stream()
                .filter(slot -> slot.start().isBefore(closing) && slot.end().isAfter(opening))
                .sorted(Comparator.comparing(TimeSlot::start))
                .toList();
    }
}
