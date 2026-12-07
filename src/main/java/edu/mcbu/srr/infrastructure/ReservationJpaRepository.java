package edu.mcbu.srr.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for stored reservations (SRR-10). */
public interface ReservationJpaRepository extends JpaRepository<ReservationEntity, Long> {
}
