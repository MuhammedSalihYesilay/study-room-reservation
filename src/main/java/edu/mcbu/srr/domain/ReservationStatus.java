package edu.mcbu.srr.domain;

/**
 * Status of a reservation (class diagram, SRR-12). Cancelled reservations do not
 * block their time slot.
 */
public enum ReservationStatus {
    ACTIVE,
    CANCELLED
}
