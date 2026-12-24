package edu.mcbu.srr.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** SRR-7: active reservations for the requested room cannot share time. */
public final class OverlapRule {

    private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("HH:mm");

    public record TimeSlot(LocalDateTime start, LocalDateTime end) {}

    public void requireNoOverlap(Reservation candidate, Iterable<TimeSlot> activeRoomSlots) {
        for (TimeSlot slot : activeRoomSlots) {
            if (candidate.getStart().isBefore(slot.end())
                    && slot.start().isBefore(candidate.getEnd())) {
                throw new ReservationConflictException(
                        "Seçilen yer " + slot.start().format(HOUR_MINUTE) + "–"
                                + slot.end().format(HOUR_MINUTE) + " saatleri arasında dolu.");
            }
        }
    }
}
