package edu.mcbu.srr.api;

import edu.mcbu.srr.application.RoomAvailabilityService;
import edu.mcbu.srr.domain.OverlapRule.TimeSlot;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * SR-15, UR-1: free intervals between 08:00 and 23:00 on a day.
 * <ul>
 * <li>SRR-36: {@code GET /api/rooms/{roomId}/free-slots?date=YYYY-MM-DD} for one room.</li>
 * <li>SRR-47: {@code GET /api/rooms/free-slots?date=YYYY-MM-DD&userId=N} for every room the
 * user may reserve; a student does not see laboratories (SR-10).</li>
 * </ul>
 * A missing or malformed date, or an unknown user, is answered with 400.
 */
@RestController
@RequestMapping("/api/rooms")
public class RoomAvailabilityController {

    private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("HH:mm");

    private final RoomAvailabilityService roomAvailabilityService;

    public RoomAvailabilityController(RoomAvailabilityService roomAvailabilityService) {
        this.roomAvailabilityService = roomAvailabilityService;
    }

    @GetMapping("/{roomId}/free-slots")
    public RoomFreeSlots freeSlots(@PathVariable("roomId") long roomId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<FreeSlot> freeSlots = roomAvailabilityService.freeSlots(roomId, date).stream()
                .map(slot -> new FreeSlot(slot.start().format(HOUR_MINUTE), slot.end().format(HOUR_MINUTE)))
                .toList();
        return new RoomFreeSlots(roomId, date.toString(), freeSlots);
    }

    @GetMapping("/free-slots")
    public AllRoomsFreeSlots freeSlotsOfAllRooms(@RequestParam("userId") long userId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<RoomEntry> rooms = roomAvailabilityService.freeSlotsOfAllRooms(userId, date).stream()
                .map(entry -> new RoomEntry(entry.room().getId(), entry.room().getName(),
                        entry.room().getType().name(), toResponse(entry.freeSlots())))
                .toList();
        return new AllRoomsFreeSlots(date.toString(), rooms);
    }

    private static List<FreeSlot> toResponse(List<TimeSlot> slots) {
        return slots.stream()
                .map(slot -> new FreeSlot(slot.start().format(HOUR_MINUTE), slot.end().format(HOUR_MINUTE)))
                .toList();
    }

    /** Response body: the room, the day and its free intervals in time order. */
    public record RoomFreeSlots(long roomId, String date, List<FreeSlot> freeSlots) {
    }

    /** Response body of SRR-47: the day and every room the user may reserve, in id order. */
    public record AllRoomsFreeSlots(String date, List<RoomEntry> rooms) {
    }

    /** One room or laboratory with its free intervals. */
    public record RoomEntry(long roomId, String name, String type, List<FreeSlot> freeSlots) {
    }

    /** One free interval, as hours and minutes of the requested day. */
    public record FreeSlot(String start, String end) {
    }
}
