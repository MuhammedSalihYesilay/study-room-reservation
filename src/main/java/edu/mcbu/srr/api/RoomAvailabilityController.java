package edu.mcbu.srr.api;

import edu.mcbu.srr.application.RoomAvailabilityService;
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
 * SRR-36 / SR-15, UR-1: {@code GET /api/rooms/{roomId}/free-slots?date=YYYY-MM-DD} lists the
 * free intervals of a room between 08:00 and 23:00 on that day. A missing or malformed date
 * is answered with 400.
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

    /** Response body: the room, the day and its free intervals in time order. */
    public record RoomFreeSlots(long roomId, String date, List<FreeSlot> freeSlots) {
    }

    /** One free interval, as hours and minutes of the requested day. */
    public record FreeSlot(String start, String end) {
    }
}
