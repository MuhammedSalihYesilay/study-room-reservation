package edu.mcbu.srr.api;

import edu.mcbu.srr.application.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** SRR-11: creates reservations through {@link ReservationService#book}. */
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

    /** Response body of a created reservation. */
    public record CreatedReservation(Long id) {
    }
}
