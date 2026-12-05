package edu.mcbu.srr.domain;

import java.time.Duration;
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

    /** SRR-8 / SR-3: maximum length of a single reservation (client interview 2026-11-25, section 3.2). */
    static final Duration MAX_DURATION = Duration.ofHours(4);

    private final LocalDateTime start;
    private final LocalDateTime end;

    public Reservation(LocalDateTime start, LocalDateTime end) {
        requireStartBeforeEnd(start, end);
        requireMaxDuration(start, end);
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

    /** SRR-8: a reservation cannot be longer than 4 hours. */
    private static void requireMaxDuration(LocalDateTime start, LocalDateTime end) {
        if (Duration.between(start, end).compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException("Reservation from " + start + " to " + end
                    + " is longer than the maximum of " + MAX_DURATION.toHours() + " hours");
        }
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }
}
