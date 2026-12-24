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

/**
 * SRR-31 / SR-21: {@code ReservationService.book} rejects a request from a user whose
 * active reservation has not ended yet (client feedback 2026-12-15, CF-1215 Q14).
 * <p>
 * The request time is fixed at 17 December 2026 10:00 (Europe/Istanbul), the same time as
 * in {@code ActiveReservationLimitRuleTest}. Existing reservations are stored directly
 * through the repository.
 */
@DataJpaTest
@ActiveProfiles("test")
@Import(ReservationService.class)
class ReservationActiveLimitTest {

    private static final long ROOM = 1L;
    private static final long OTHER_ROOM = 2L;
    private static final long OWNER = 7L;
    private static final long OTHER_OWNER = 8L;
    private static final LocalDateTime REQUEST_TIME = LocalDateTime.of(2026, 12, 17, 10, 0);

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
        DirectoryFixtures.studyRooms(resources, ROOM, OTHER_ROOM);
        DirectoryFixtures.students(users, OWNER, OTHER_OWNER);
    }

    @Test
    void rejectsARequestWhileTheUsersReservationIsRunningAndStoresNothing() {
        saveActiveReservation(OWNER, REQUEST_TIME.minusMinutes(30), REQUEST_TIME.plusHours(1));
        long countBefore = repository.count();

        assertThrows(IllegalArgumentException.class,
                () -> service.book(OTHER_ROOM, OWNER, REQUEST_TIME.plusHours(4), REQUEST_TIME.plusHours(5)));

        assertEquals(countBefore, repository.count());
    }

    @Test
    void rejectsARequestWhileTheUsersReservationIsStillAhead() {
        saveActiveReservation(OWNER, REQUEST_TIME.plusDays(1), REQUEST_TIME.plusDays(1).plusHours(2));
        long countBefore = repository.count();

        assertThrows(IllegalArgumentException.class,
                () -> service.book(OTHER_ROOM, OWNER, REQUEST_TIME.plusHours(2), REQUEST_TIME.plusHours(3)));

        assertEquals(countBefore, repository.count());
    }

    @Test
    void acceptsARequestWhenTheUsersReservationHasEnded() {
        saveActiveReservation(OWNER, REQUEST_TIME.minusHours(2), REQUEST_TIME.minusHours(1));

        Long newId = service.book(ROOM, OWNER, REQUEST_TIME.plusHours(2), REQUEST_TIME.plusHours(3));

        assertStoredReservation(newId, ROOM, REQUEST_TIME.plusHours(2), REQUEST_TIME.plusHours(3));
    }

    @Test
    void acceptsARequestWhenTheUsersReservationWasCancelled() {
        Long cancelledId = saveActiveReservation(OWNER, REQUEST_TIME.plusHours(2), REQUEST_TIME.plusHours(3));
        entityManager.createQuery("update ReservationEntity r set r.status = :status where r.id = :id")
                .setParameter("status", ReservationStatus.CANCELLED)
                .setParameter("id", cancelledId)
                .executeUpdate();
        entityManager.clear();

        Long newId = service.book(OTHER_ROOM, OWNER, REQUEST_TIME.plusHours(4), REQUEST_TIME.plusHours(5));

        assertStoredReservation(newId, OTHER_ROOM, REQUEST_TIME.plusHours(4), REQUEST_TIME.plusHours(5));
    }

    @Test
    void acceptsARequestWhenOnlyAnotherUserHasAnActiveReservation() {
        saveActiveReservation(OTHER_OWNER, REQUEST_TIME.plusHours(2), REQUEST_TIME.plusHours(3));

        Long newId = service.book(OTHER_ROOM, OWNER, REQUEST_TIME.plusHours(2), REQUEST_TIME.plusHours(3));

        assertStoredReservation(newId, OTHER_ROOM, REQUEST_TIME.plusHours(2), REQUEST_TIME.plusHours(3));
    }

    private void assertStoredReservation(Long id, long room, LocalDateTime start, LocalDateTime end) {
        entityManager.flush();
        entityManager.clear();
        ReservationEntity stored = repository.findById(id).orElseThrow();
        assertAll(
                () -> assertEquals(room, stored.getResourceId()),
                () -> assertEquals(OWNER, stored.getOwnerId()),
                () -> assertEquals(start, stored.getStartTime()),
                () -> assertEquals(end, stored.getEndTime()),
                () -> assertEquals(ReservationStatus.ACTIVE, stored.getStatus()));
    }

    private Long saveActiveReservation(long owner, LocalDateTime start, LocalDateTime end) {
        return repository.saveAndFlush(new ReservationEntity(new Reservation(start, end), ROOM, owner))
                .getId();
    }

    /** Fixed request time: 17 December 2026 10:00 in Europe/Istanbul. */
    @TestConfiguration
    static class FixedClockConfig {

        @Bean
        Clock clock() {
            ZoneId istanbul = ZoneId.of("Europe/Istanbul");
            return Clock.fixed(REQUEST_TIME.atZone(istanbul).toInstant(), istanbul);
        }
    }
}
