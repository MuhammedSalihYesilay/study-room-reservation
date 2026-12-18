package edu.mcbu.srr.api;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** SRR-11: request body of {@code POST /api/reservations}. */
public record CreateReservationRequest(
        @NotNull Long resourceId,
        @NotNull Long ownerId,
        @NotNull LocalDateTime start,
        @NotNull LocalDateTime end) {
}
