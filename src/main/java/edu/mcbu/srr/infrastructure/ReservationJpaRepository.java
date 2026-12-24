package edu.mcbu.srr.infrastructure;

import edu.mcbu.srr.domain.ReservationStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** Spring Data repository for stored reservations (SRR-10). */
public interface ReservationJpaRepository extends JpaRepository<ReservationEntity, Long> {

    /** Serialize concurrent cancellations of the same row until commit. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ReservationEntity> findForUpdateById(Long id);

    List<ReservationEntity> findByResourceIdAndStatus(Long resourceId, ReservationStatus status);

    /** SRR-46 / SR-14: every reservation, active or cancelled, in start order. */
    List<ReservationEntity> findAllByOrderByStartTimeAscIdAsc();

    /** SRR-31 / SR-21: the reservations of one user with the given status. */
    List<ReservationEntity> findByOwnerIdAndStatus(Long ownerId, ReservationStatus status);
}
