package edu.mcbu.srr.domain;

import java.time.LocalDateTime;

/**
 * A reservation of a study room or laboratory for a time interval.
 * <p>
 * The constructor enforces the business rules, so a rejected request never
 * creates a {@code Reservation}. Each rule has its own private check method
 * (one per Jira item) so that rules can be added in parallel with few
 * merge conflicts. Rule values come only from the client interview record
 * ({@code docs/meetings/2026-11-25-client-interview.md}).
 */
public class Reservation {

    private final LocalDateTime start;
    private final LocalDateTime end;

    public Reservation(LocalDateTime start, LocalDateTime end) {
        requireStartBeforeEnd(start, end);
        this.start = start;
        this.end = end;
    }

    /** SRR-9: the start of a reservation must be before its end. */
    private static void requireStartBeforeEnd(LocalDateTime start, LocalDateTime end) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException(
                    "Reservation start (" + start + ") must be before its end (" + end + ")");
        }
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }
}
