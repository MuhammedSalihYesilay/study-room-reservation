package edu.mcbu.srr.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.domain.ReservationStatus;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.DirectoryFixtures;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import edu.mcbu.srr.infrastructure.ResourceJpaRepository;
import edu.mcbu.srr.infrastructure.UserJpaRepository;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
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

    @Autowired
    private ResourceJpaRepository resources;

    @Autowired
    private UserJpaRepository users;

    /** SRR-33: book only accepts rooms and users that exist. */
    @BeforeEach
    void saveRoomsAndUsers() {
        DirectoryFixtures.studyRooms(resources, ROOM, ROOM + 1);
        DirectoryFixtures.students(users, EXISTING_OWNER, NEW_OWNER);
    }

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

    @Test
    void acceptsAnAdjacentReservationInTheSameRoom() {
        saveActiveReservation();

        Long newId = service.book(ROOM, NEW_OWNER, ELEVEN, ELEVEN.plusHours(1));

        assertStoredReservation(newId, ROOM, ELEVEN, ELEVEN.plusHours(1));
    }

    @Test
    void acceptsTheSameSlotWhenTheExistingReservationWasCancelled() {
        Long existingId = saveActiveReservation();
        entityManager.createQuery("update ReservationEntity r set r.status = :status where r.id = :id")
                .setParameter("status", ReservationStatus.CANCELLED)
                .setParameter("id", existingId)
                .executeUpdate();
        entityManager.clear();

        Long newId = service.book(ROOM, NEW_OWNER, TEN, ELEVEN);

        assertStoredReservation(newId, ROOM, TEN, ELEVEN);
        assertEquals(ReservationStatus.CANCELLED,
                repository.findById(existingId).orElseThrow().getStatus());
    }

    @Test
    void acceptsAnOverlappingSlotInAnotherRoomForAnotherUser() {
        saveActiveReservation();
        long otherRoom = ROOM + 1;

        Long newId = service.book(otherRoom, NEW_OWNER, TEN, ELEVEN);

        assertStoredReservation(newId, otherRoom, TEN, ELEVEN);
    }

    @Test
    void acceptsAnAdjacentReservationEndingAtTheExistingStart() {
        saveActiveReservation();
        LocalDateTime nine = TEN.minusHours(1);

        Long newId = service.book(ROOM, NEW_OWNER, nine, TEN);

        assertStoredReservation(newId, ROOM, nine, TEN);
    }

    @Test
    void rejectsAReservationEnclosingTheExistingSlot() {
        saveActiveReservation();

        assertThrows(IllegalArgumentException.class,
                () -> service.book(ROOM, NEW_OWNER, TEN.minusHours(1), ELEVEN.plusHours(1)));
    }

    @Test
    void rejectsAnIdenticalSlotInTheSameRoom() {
        saveActiveReservation();

        assertThrows(IllegalArgumentException.class,
                () -> service.book(ROOM, NEW_OWNER, TEN, ELEVEN));
    }


    private void assertStoredReservation(Long id, long room, LocalDateTime start, LocalDateTime end) {
        entityManager.flush();
        entityManager.clear();
        ReservationEntity newReservation = repository.findById(id).orElseThrow();
        assertAll(
                () -> assertEquals(room, newReservation.getResourceId()),
                () -> assertEquals(NEW_OWNER, newReservation.getOwnerId()),
                () -> assertEquals(start, newReservation.getStartTime()),
                () -> assertEquals(end, newReservation.getEndTime()),
                () -> assertEquals(ReservationStatus.ACTIVE, newReservation.getStatus()));
    }

    private Long saveActiveReservation() {
        return repository.saveAndFlush(
                new ReservationEntity(new Reservation(TEN, ELEVEN), ROOM, EXISTING_OWNER))
                .getId();
    }

    /** SRR-11: fixed request time (17 Dec 2026 08:00, Istanbul) so the fixed dates stay inside the booking window. */
    @TestConfiguration
    static class FixedClockConfig {

        @Bean
        Clock clock() {
            ZoneId istanbul = ZoneId.of("Europe/Istanbul");
            return Clock.fixed(LocalDateTime.of(2026, 12, 17, 8, 0).atZone(istanbul).toInstant(), istanbul);
        }
    }
}
