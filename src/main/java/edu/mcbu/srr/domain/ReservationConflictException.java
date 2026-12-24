package edu.mcbu.srr.domain;

/**
 * SRR-35 / SR-6, SR-9: the requested time of a resource is already taken by another active
 * reservation. The API answers it with 409 Conflict; every other broken rule stays a plain
 * {@link IllegalArgumentException} and is answered with 400 (Sprint 2 Review, decision 5).
 */
public class ReservationConflictException extends IllegalArgumentException {

    public ReservationConflictException(String message) {
        super(message);
    }
}
