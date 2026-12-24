package edu.mcbu.srr.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.mcbu.srr.domain.ResourceType;
import edu.mcbu.srr.domain.Role;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import edu.mcbu.srr.infrastructure.ResourceEntity;
import edu.mcbu.srr.infrastructure.ResourceJpaRepository;
import edu.mcbu.srr.infrastructure.UserEntity;
import edu.mcbu.srr.infrastructure.UserJpaRepository;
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
 * SRR-33 / SR-10 (v2): {@code ReservationService.book} reads the role of the owner and
 * the type of the resource from the database and applies {@code ResourceAccessRule}.
 * Students reserve study rooms only; academic staff and the administrator also reserve
 * laboratories (client feedback 2026-12-03 and 2026-12-08). A request for a resource or
 * a user that does not exist is rejected, because its role or type cannot be checked.
 * A rejected request stores nothing.
 */
@DataJpaTest
@ActiveProfiles("test")
@Import(ReservationService.class)
class ReservationRoleRuleTest {

    private static final long STUDY_ROOM = 3301L;
    private static final long LABORATORY = 3302L;
    private static final long UNKNOWN_RESOURCE = 3399L;
    private static final long STUDENT = 33001L;
    private static final long ACADEMIC_STAFF = 33002L;
    private static final long ADMINISTRATOR = 33003L;
    private static final long UNKNOWN_USER = 33999L;
    private static final LocalDateTime TEN = LocalDateTime.of(2026, 12, 17, 10, 0);
    private static final LocalDateTime ELEVEN = TEN.plusHours(1);

    @Autowired
    private ReservationService service;

    @Autowired
    private ReservationJpaRepository reservations;

    @Autowired
    private ResourceJpaRepository resources;

    @Autowired
    private UserJpaRepository users;

    @BeforeEach
    void saveResourcesAndUsers() {
        resources.save(new ResourceEntity(STUDY_ROOM, "Test Study Room", ResourceType.STUDY_ROOM));
        resources.save(new ResourceEntity(LABORATORY, "Test Laboratory", ResourceType.LABORATORY));
        users.save(new UserEntity(STUDENT, "Test Student", Role.STUDENT));
        users.save(new UserEntity(ACADEMIC_STAFF, "Test Academic", Role.ACADEMIC_STAFF));
        users.save(new UserEntity(ADMINISTRATOR, "Test Administrator", Role.ADMINISTRATOR));
        users.flush();
    }

    @Test
    void studentCannotReserveALaboratoryAndNothingIsStored() {
        long countBefore = reservations.count();

        assertThrows(IllegalArgumentException.class,
                () -> service.book(LABORATORY, STUDENT, TEN, ELEVEN));

        assertEquals(countBefore, reservations.count());
    }

    @Test
    void studentReservesAStudyRoom() {
        assertStored(service.book(STUDY_ROOM, STUDENT, TEN, ELEVEN), STUDY_ROOM, STUDENT);
    }

    @Test
    void academicStaffReservesALaboratory() {
        assertStored(service.book(LABORATORY, ACADEMIC_STAFF, TEN, ELEVEN), LABORATORY, ACADEMIC_STAFF);
    }

    @Test
    void administratorReservesALaboratory() {
        assertStored(service.book(LABORATORY, ADMINISTRATOR, TEN, ELEVEN), LABORATORY, ADMINISTRATOR);
    }

    @Test
    void rejectsAResourceThatDoesNotExistAndStoresNothing() {
        long countBefore = reservations.count();

        assertThrows(IllegalArgumentException.class,
                () -> service.book(UNKNOWN_RESOURCE, STUDENT, TEN, ELEVEN));

        assertEquals(countBefore, reservations.count());
    }

    @Test
    void rejectsAUserThatDoesNotExistAndStoresNothing() {
        long countBefore = reservations.count();

        assertThrows(IllegalArgumentException.class,
                () -> service.book(STUDY_ROOM, UNKNOWN_USER, TEN, ELEVEN));

        assertEquals(countBefore, reservations.count());
    }

    private void assertStored(Long id, long resourceId, long ownerId) {
        assertNotNull(id);
        ReservationEntity stored = reservations.findById(id).orElseThrow();
        assertAll(
                () -> assertEquals(resourceId, stored.getResourceId()),
                () -> assertEquals(ownerId, stored.getOwnerId()));
    }

    /** Fixed request time (17 Dec 2026 08:00, Istanbul) so the fixed dates stay inside the booking window. */
    @TestConfiguration
    static class FixedClockConfig {

        @Bean
        Clock clock() {
            ZoneId istanbul = ZoneId.of("Europe/Istanbul");
            return Clock.fixed(LocalDateTime.of(2026, 12, 17, 8, 0).atZone(istanbul).toInstant(), istanbul);
        }
    }
}
