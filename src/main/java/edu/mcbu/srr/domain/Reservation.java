package edu.mcbu.srr.domain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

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

    /** SRR-14 / SR-4: minimum length of a single reservation (client feedback 2026-12-03, section 4). */
    static final Duration MIN_DURATION = Duration.ofHours(1);

    /** SRR-18 / SR-18: reservations use 30-minute slots (client review 2026-12-03). */
    static final Duration SLOT_LENGTH = Duration.ofMinutes(30);

    /** SR-2: opening hours; also used by {@link FreeSlotCalculator} (SR-15). */
    static final LocalTime OPENING_TIME = LocalTime.of(8, 0);
    static final LocalTime CLOSING_TIME = LocalTime.of(23, 0);

    private final LocalDateTime start;
    private final LocalDateTime end;

    public Reservation(LocalDateTime start, LocalDateTime end) {
        requireStartBeforeEnd(start, end);
        requireWithinOpeningHours(start, end);
        requireMaxDuration(start, end);
        requireMinDuration(start, end);
        requireHalfHourSlots(start, end);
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

    /** SRR-14: a reservation cannot be shorter than 1 hour. */
    private static void requireMinDuration(LocalDateTime start, LocalDateTime end) {
        if (Duration.between(start, end).compareTo(MIN_DURATION) < 0) {
            throw new IllegalArgumentException("Reservation from " + start + " to " + end
                    + " is shorter than the minimum of " + MIN_DURATION.toHours() + " hour");
        }
    }

    /** SRR-18 / SR-18: a reservation starts and ends on a full or half hour (client review 2026-12-03). */
    private static void requireHalfHourSlots(LocalDateTime start, LocalDateTime end) {
        if (!isOnSlotBoundary(start) || !isOnSlotBoundary(end)) {
            throw new IllegalArgumentException("Reservation from " + start + " to " + end
                    + " must start and end on a full or half hour ("
                    + SLOT_LENGTH.toMinutes() + "-minute slots)");
        }
    }

    /** True if the time is exactly on a slot boundary, with no extra seconds or nanoseconds. */
    private static boolean isOnSlotBoundary(LocalDateTime time) {
        return time.toLocalTime().toNanoOfDay() % SLOT_LENGTH.toNanos() == 0;
    }

    private static void requireWithinOpeningHours(LocalDateTime start, LocalDateTime end) {
        if (!start.toLocalDate().equals(end.toLocalDate())
                || start.toLocalTime().isBefore(OPENING_TIME)
                || end.toLocalTime().isAfter(CLOSING_TIME)) {
            throw new IllegalArgumentException(
                    "Reservation must be within daily opening hours (08:00–23:00)");
        }
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }
}
