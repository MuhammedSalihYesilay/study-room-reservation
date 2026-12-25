package edu.mcbu.srr.application;

import edu.mcbu.srr.domain.ActiveReservationLimitRule;
import edu.mcbu.srr.domain.BookingWindowRule;
import edu.mcbu.srr.domain.CancellationRule;
import edu.mcbu.srr.domain.OverlapRule;
import edu.mcbu.srr.domain.OverlapRule.TimeSlot;
import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.domain.ReservationStatus;
import edu.mcbu.srr.domain.ResourceAccessRule;
import edu.mcbu.srr.domain.Role;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import edu.mcbu.srr.infrastructure.ResourceEntity;
import edu.mcbu.srr.infrastructure.ResourceJpaRepository;
import edu.mcbu.srr.infrastructure.UserEntity;
import edu.mcbu.srr.infrastructure.UserJpaRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class ReservationService {

    private final ReservationJpaRepository repository;
    private final ResourceJpaRepository resources;
    private final UserJpaRepository users;
    private final OverlapRule overlapRule = new OverlapRule();
    private final BookingWindowRule bookingWindowRule;
    private final ActiveReservationLimitRule activeReservationLimitRule;
    private final TransactionTemplate transaction;
    private final Clock clock;
    private final CancellationRule cancellationRule = new CancellationRule();

    /**
     * SRR-21 / SR-9: one booking at a time, so the checks and the insert of two
     * simultaneous requests cannot interleave. The transaction is committed inside the
     * lock; with {@code @Transactional} on {@link #book} the commit would happen after
     * the lock is released and the second request could still miss the first row.
     * The lock is held by this application instance only (one app container in
     * compose.yaml).
     */
    private final ReentrantLock bookingLock = new ReentrantLock();

    public ReservationService(ReservationJpaRepository repository, ResourceJpaRepository resources,
            UserJpaRepository users, Clock clock, PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.resources = resources;
        this.users = users;
        this.bookingWindowRule = new BookingWindowRule(clock);
        this.activeReservationLimitRule = new ActiveReservationLimitRule(clock);
        this.transaction = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    /**
     * SR-12, SR-13: a user cancels their own reservation at least 30 minutes before the start.
     * SRR-32 / SR-14: the administrator cancels any active reservation at any time.
     */
    public ReservationStatus cancel(long reservationId, long userId) {
        LocalDateTime requestedAt = LocalDateTime.now(clock);
        return transaction.execute(status -> {
            ReservationEntity row = repository.findForUpdateById(reservationId)
                    .orElseThrow(() -> new IllegalArgumentException("Rezervasyon bulunamadı."));
            if (!isAdministrator(userId)) {
                cancellationRule.requireAllowed(userId, row.getOwnerId(), row.getStartTime(), requestedAt);
            }
            row.cancel();
            return row.getStatus();
        });
    }

    /** SRR-46 / SR-14: only the administrator sees the reservations of all users. */
    public List<ReservationEntity> listAll(long userId) {
        if (!isAdministrator(userId)) {
            throw new IllegalArgumentException("Tüm rezervasyonları yalnızca yönetici görüntüleyebilir.");
        }
        return repository.findAllByOrderByStartTimeAscIdAsc();
    }

    /** The role comes from the stored user, never from the request (SRR-33). */
    private boolean isAdministrator(long userId) {
        return users.findById(userId)
                .filter(user -> user.getRole() == Role.ADMINISTRATOR)
                .isPresent();
    }

    public Long book(long resourceId, long ownerId, LocalDateTime start, LocalDateTime end) {
        bookingLock.lock();
        try {
            return transaction.execute(status -> checkAndSave(resourceId, ownerId, start, end));
        } finally {
            bookingLock.unlock();
        }
    }

    private Long checkAndSave(long resourceId, long ownerId, LocalDateTime start, LocalDateTime end) {
        requireRoleMayReserveResource(resourceId, ownerId);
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

    /**
     * SRR-33 / SR-10 (v2): the role comes from the stored user and the type from the
     * stored resource, never from the request. A resource or user that does not exist
     * is rejected, because its type or role cannot be checked.
     */
    private void requireRoleMayReserveResource(long resourceId, long ownerId) {
        ResourceEntity resource = resources.findById(resourceId)
                .orElseThrow(() -> new IllegalArgumentException("Oda veya laboratuvar bulunamadı."));
        UserEntity owner = users.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı bulunamadı."));
        ResourceAccessRule.requireAllowed(owner.getRole(), resource.getType());
    }
}
