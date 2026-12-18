package edu.mcbu.srr.application;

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

    public ReservationService(ReservationJpaRepository repository, Clock clock) {
        this.repository = repository;
        this.bookingWindowRule = new BookingWindowRule(clock);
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
        return repository.save(new ReservationEntity(candidate, resourceId, ownerId)).getId();
    }
}
