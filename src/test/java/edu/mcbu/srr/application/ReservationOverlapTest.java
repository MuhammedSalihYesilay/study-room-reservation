package edu.mcbu.srr.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.domain.ReservationStatus;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@Import(ReservationService.class)
class ReservationOverlapTest {

    private static final long ROOM = 1L;
    private static final long EXISTING_OWNER = 7L;
    private static final long NEW_OWNER = 8L;
    private static final LocalDateTime TEN = LocalDateTime.of(2026, 12, 17, 10, 0);
    private static final LocalDateTime ELEVEN = TEN.plusHours(1);

    @Autowired
    private ReservationService service;

    @Autowired
    private ReservationJpaRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void rejectsOverlapAndPreservesTheExistingReservation() {
        Long existingId = saveActiveReservation();
        long countBefore = repository.count();

        assertThrows(IllegalArgumentException.class,
                () -> service.book(ROOM, NEW_OWNER, TEN.plusMinutes(30), ELEVEN.plusMinutes(30)));

        entityManager.clear();
        ReservationEntity existing = repository.findById(existingId).orElseThrow();
        assertAll(
                () -> assertEquals(countBefore, repository.count()),
                () -> assertEquals(ROOM, existing.getResourceId()),
                () -> assertEquals(EXISTING_OWNER, existing.getOwnerId()),
                () -> assertEquals(TEN, existing.getStartTime()),
                () -> assertEquals(ELEVEN, existing.getEndTime()),
                () -> assertEquals(ReservationStatus.ACTIVE, existing.getStatus()));
    }

    private Long saveActiveReservation() {
        return repository.saveAndFlush(
                new ReservationEntity(new Reservation(TEN, ELEVEN), ROOM, EXISTING_OWNER))
                .getId();
    }
}
