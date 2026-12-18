package edu.mcbu.srr.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * SRR-19 / SR-19 (v2): the administrator may create reservations for study rooms and
 * laboratories, and the same rules apply to them as to other users.
 * Source: CR-1203; client feedback 2026-12-08 (Q13), change request CR-1.
 * <p>
 * These are verification tests, not a TDD cycle: the rules already in main do not
 * depend on the role, so these tests passed on their first run. Each request is
 * checked in the order of FS-1: first the role and resource type
 * ({@link ResourceAccessRule}), then the time rules in the {@link Reservation}
 * constructor. Rules that are not in main yet (SR-5, SR-6/SR-7, SR-18) are covered
 * when their PRs are merged.
 */
class AdministratorReservationTest {

    private static final LocalDateTime DAY = LocalDateTime.of(2026, 12, 21, 0, 0);

    @Test
    @DisplayName("The administrator may reserve a study room, 10:00-12:00")
    void administratorMayReserveStudyRoom() {
        Reservation reservation = reserveAsAdministrator(ResourceType.STUDY_ROOM, DAY.withHour(10), DAY.withHour(12));

        assertEquals(DAY.withHour(10), reservation.getStart());
        assertEquals(DAY.withHour(12), reservation.getEnd());
    }

    @Test
    @DisplayName("The administrator may reserve a laboratory, 14:00-18:00 (exactly 4 hours)")
    void administratorMayReserveLaboratory() {
        Reservation reservation = reserveAsAdministrator(ResourceType.LABORATORY, DAY.withHour(14), DAY.withHour(18));

        assertEquals(DAY.withHour(14), reservation.getStart());
        assertEquals(DAY.withHour(18), reservation.getEnd());
    }

    @Test
    @DisplayName("SR-3: the administrator's laboratory request longer than 4 hours (10:00-14:30) is rejected")
    void administratorRequestLongerThanFourHoursIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> reserveAsAdministrator(
                ResourceType.LABORATORY, DAY.withHour(10), DAY.withHour(14).withMinute(30)));
    }

    @Test
    @DisplayName("SR-4: the administrator's study room request shorter than 1 hour (10:00-10:30) is rejected")
    void administratorRequestShorterThanOneHourIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> reserveAsAdministrator(
                ResourceType.STUDY_ROOM, DAY.withHour(10), DAY.withHour(10).withMinute(30)));
    }

    @Test
    @DisplayName("SR-2: the administrator's laboratory request that ends after 23:00 (21:00-00:00) is rejected")
    void administratorRequestOutsideOpeningHoursIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> reserveAsAdministrator(
                ResourceType.LABORATORY, DAY.withHour(21), DAY.plusDays(1)));
    }

    @Test
    @DisplayName("SR-1: the administrator's request whose start is not before its end (12:00-10:00) is rejected")
    void administratorRequestWithStartAfterEndIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> reserveAsAdministrator(
                ResourceType.STUDY_ROOM, DAY.withHour(12), DAY.withHour(10)));
    }

    /** The request flow of FS-1 for the administrator: role check first, then the time rules. */
    private static Reservation reserveAsAdministrator(ResourceType type, LocalDateTime start, LocalDateTime end) {
        ResourceAccessRule.requireAllowed(Role.ADMINISTRATOR, type);
        return new Reservation(start, end);
    }
}
