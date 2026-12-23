package edu.mcbu.srr.application;

import edu.mcbu.srr.domain.FreeSlotCalculator;
import edu.mcbu.srr.domain.OverlapRule.TimeSlot;
import edu.mcbu.srr.domain.ReservationStatus;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SRR-36 / SR-15, UR-1: the free intervals of one room on one day. Only active
 * reservations are loaded, so a cancelled reservation shows as free (SR-8).
 */
@Service
public class RoomAvailabilityService {

    private final ReservationJpaRepository repository;
    private final FreeSlotCalculator freeSlotCalculator = new FreeSlotCalculator();

    public RoomAvailabilityService(ReservationJpaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TimeSlot> freeSlots(long roomId, LocalDate day) {
        List<TimeSlot> activeReservations = repository
                .findByResourceIdAndStatus(roomId, ReservationStatus.ACTIVE)
                .stream()
                .map(row -> new TimeSlot(row.getStartTime(), row.getEndTime()))
                .toList();
        return freeSlotCalculator.freeSlots(day, activeReservations);
    }
}
