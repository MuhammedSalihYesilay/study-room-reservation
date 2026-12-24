package edu.mcbu.srr.api;

import edu.mcbu.srr.application.ReservationService;
import edu.mcbu.srr.domain.ReservationStatus;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Creates, cancels and lists reservations. */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedReservation create(@Valid @RequestBody CreateReservationRequest request) {
        Long id = reservationService.book(
                request.resourceId(), request.ownerId(), request.start(), request.end());
        return new CreatedReservation(id);
    }

    @GetMapping
    public List<ReservationDetails> listAll(@RequestParam("userId") long userId) {
        return reservationService.listAll(userId).stream()
                .map(row -> new ReservationDetails(row.getId(), row.getResourceId(), row.getOwnerId(),
                        row.getStartTime(), row.getEndTime(), row.getStatus()))
                .toList();
    }

    @PostMapping("/{id}/cancel")
    public CancelledReservation cancel(@PathVariable("id") long id, @RequestParam("userId") long userId) {
        return new CancelledReservation(id, reservationService.cancel(id, userId));
    }

    /** One reservation in the administrator's list. */
    public record ReservationDetails(Long id, Long resourceId, Long ownerId,
            LocalDateTime start, LocalDateTime end, ReservationStatus status) {
    }

    public record CancelledReservation(long id, ReservationStatus status) {
    }

    /** Response body of a created reservation. */
    public record CreatedReservation(Long id) {
    }
}
