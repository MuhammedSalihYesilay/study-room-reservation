package edu.mcbu.srr.domain;

import edu.mcbu.srr.domain.OverlapRule.TimeSlot;
import java.time.LocalDate;
import java.util.List;

/**
 * SRR-36 / SR-15: the free intervals of one room on one day, between the opening hours
 * 08:00 and 23:00, given the room's active reservations.
 * <p>
 * The caller passes only active reservations, so a cancelled reservation shows as free
 * (SR-8).
 */
public final class FreeSlotCalculator {

    public List<TimeSlot> freeSlots(LocalDate day, List<TimeSlot> activeReservations) {
        return List.of();
    }
}
