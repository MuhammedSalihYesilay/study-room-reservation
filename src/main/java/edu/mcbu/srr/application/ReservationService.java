package edu.mcbu.srr.application;

import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private final ReservationJpaRepository repository;

    public ReservationService(ReservationJpaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Long book(long resourceId, long ownerId, LocalDateTime start, LocalDateTime end) {
        Reservation candidate = new Reservation(start, end);
        return repository.save(new ReservationEntity(candidate, resourceId, ownerId)).getId();
    }
}
