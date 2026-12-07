package edu.mcbu.srr.infrastructure;

import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.domain.ReservationStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Database row for a {@link Reservation} (SRR-10).
 * <p>
 * Skeleton only: the fields exist but are not filled yet, so the SRR-10 Red test
 * compiles and fails on an assertion.
 */
@Entity
@Table(name = "reservation")
public class ReservationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long resourceId;

    private Long ownerId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    /** Required by JPA. */
    protected ReservationEntity() {
    }

    public ReservationEntity(Reservation reservation, Long resourceId, Long ownerId) {
    }

    public Long getId() {
        return id;
    }

    public Long getResourceId() {
        return resourceId;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}
