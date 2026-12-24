package edu.mcbu.srr.domain;

import java.time.LocalDateTime;

/** SRR-7: active reservations for the requested room cannot share time. */
public final class OverlapRule {

    public record TimeSlot(LocalDateTime start, LocalDateTime end) {}

    public void requireNoOverlap(Reservation candidate, Iterable<TimeSlot> activeRoomSlots) {
        for (TimeSlot slot : activeRoomSlots) {
            if (candidate.getStart().isBefore(slot.end())
                    && slot.start().isBefore(candidate.getEnd())) {
                throw new ReservationConflictException(
                        "The room already has a reservation from " + slot.start()
                                + " to " + slot.end());
            }
        }
    }
}
