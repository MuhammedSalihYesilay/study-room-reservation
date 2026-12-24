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
 * The domain class stays free of framework dependencies; this class maps it to the
 * {@code reservation} table. The resource and the owner are stored by id until
 * {@code Resource} and {@code User} exist in the domain.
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

    /**
     * Creates the row for a new reservation. A new reservation is always
     * {@link ReservationStatus#ACTIVE}.
     */
    public ReservationEntity(Reservation reservation, Long resourceId, Long ownerId) {
        this.resourceId = resourceId;
        this.ownerId = ownerId;
        this.startTime = reservation.getStart();
        this.endTime = reservation.getEnd();
        this.status = ReservationStatus.ACTIVE;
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

    public void cancel() {
        if (status != ReservationStatus.ACTIVE) {
            throw new IllegalArgumentException("Rezervasyon zaten iptal edilmiş.");
        }
        status = ReservationStatus.CANCELLED;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}
