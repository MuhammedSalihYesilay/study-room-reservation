package edu.mcbu.srr.application;

import edu.mcbu.srr.domain.ActiveReservationLimitRule;
import edu.mcbu.srr.domain.BookingWindowRule;
import edu.mcbu.srr.domain.OverlapRule;
import edu.mcbu.srr.domain.OverlapRule.TimeSlot;
import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.domain.ReservationStatus;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private final ReservationJpaRepository repository;
    private final OverlapRule overlapRule = new OverlapRule();
    private final BookingWindowRule bookingWindowRule;
    private final ActiveReservationLimitRule activeReservationLimitRule;

    public ReservationService(ReservationJpaRepository repository, Clock clock) {
        this.repository = repository;
        this.bookingWindowRule = new BookingWindowRule(clock);
        this.activeReservationLimitRule = new ActiveReservationLimitRule(clock);
    }

    @Transactional
    public Long book(long resourceId, long ownerId, LocalDateTime start, LocalDateTime end) {
        bookingWindowRule.requireWithinBookingWindow(start);
        Reservation candidate = new Reservation(start, end);
        List<TimeSlot> activeRoomSlots = repository
                .findByResourceIdAndStatus(resourceId, ReservationStatus.ACTIVE)
                .stream()
                .map(row -> new TimeSlot(row.getStartTime(), row.getEndTime()))
                .toList();
        overlapRule.requireNoOverlap(candidate, activeRoomSlots);
        List<LocalDateTime> ownerActiveEnds = repository
                .findByOwnerIdAndStatus(ownerId, ReservationStatus.ACTIVE)
                .stream()
                .map(ReservationEntity::getEndTime)
                .toList();
        activeReservationLimitRule.requireNoUnfinishedReservation(ownerActiveEnds);
        return repository.save(new ReservationEntity(candidate, resourceId, ownerId)).getId();
    }
}
