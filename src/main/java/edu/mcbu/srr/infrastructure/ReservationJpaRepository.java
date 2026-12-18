package edu.mcbu.srr.infrastructure;

import edu.mcbu.srr.domain.ReservationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for stored reservations (SRR-10). */
public interface ReservationJpaRepository extends JpaRepository<ReservationEntity, Long> {

    List<ReservationEntity> findByResourceIdAndStatus(Long resourceId, ReservationStatus status);

    /** SRR-31 / SR-21: the reservations of one user with the given status. */
    List<ReservationEntity> findByOwnerIdAndStatus(Long ownerId, ReservationStatus status);
}
