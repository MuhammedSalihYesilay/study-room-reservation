package edu.mcbu.srr.application;

import edu.mcbu.srr.domain.FreeSlotCalculator;
import edu.mcbu.srr.domain.OverlapRule.TimeSlot;
import edu.mcbu.srr.domain.ReservationStatus;
import edu.mcbu.srr.domain.ResourceAccessRule;
import edu.mcbu.srr.domain.Role;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import edu.mcbu.srr.infrastructure.ResourceEntity;
import edu.mcbu.srr.infrastructure.ResourceJpaRepository;
import edu.mcbu.srr.infrastructure.UserJpaRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SRR-36, SRR-47 / SR-15, UR-1: the free intervals of rooms on one day. Only active
 * reservations are loaded, so a cancelled reservation shows as free (SR-8).
 */
@Service
public class RoomAvailabilityService {

    private final ReservationJpaRepository repository;
    private final ResourceJpaRepository resources;
    private final UserJpaRepository users;
    private final FreeSlotCalculator freeSlotCalculator = new FreeSlotCalculator();

    public RoomAvailabilityService(ReservationJpaRepository repository, ResourceJpaRepository resources,
            UserJpaRepository users) {
        this.repository = repository;
        this.resources = resources;
        this.users = users;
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

    /**
     * SRR-47: every resource the user may reserve (SR-10, read from the stored role), in id
     * order, with its free intervals on the day.
     */
    @Transactional(readOnly = true)
    public List<ResourceFreeSlots> freeSlotsOfAllRooms(long userId, LocalDate day) {
        Role role = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı bulunamadı."))
                .getRole();
        return resources.findAll(Sort.by("id")).stream()
                .filter(resource -> ResourceAccessRule.mayReserve(role, resource.getType()))
                .map(resource -> new ResourceFreeSlots(resource, freeSlots(resource.getId(), day)))
                .toList();
    }

    /** One resource and its free intervals in time order. */
    public record ResourceFreeSlots(ResourceEntity room, List<TimeSlot> freeSlots) {
    }
}
