package edu.mcbu.srr.domain;

import java.time.LocalDateTime;

/**
 * A reservation of a study room or laboratory for a time interval.
 * Business rules are added test-first (TDD), one Jira item at a time.
 */
public class Reservation {

    private final LocalDateTime start;
    private final LocalDateTime end;

    public Reservation(LocalDateTime start, LocalDateTime end) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Reservation start must be before its end");
        }
        this.start = start;
        this.end = end;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }
}
