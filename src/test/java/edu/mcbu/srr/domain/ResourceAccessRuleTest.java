package edu.mcbu.srr.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * SRR-16 / SR-10: students may reserve study rooms only; academic staff and the
 * administrator may reserve study rooms and laboratories.
 * Source: client feedback 2026-12-03 (Q4, Q5) and 2026-12-08 (Q13, administrator).
 */
class ResourceAccessRuleTest {

    @Test
    @DisplayName("A student's request for a laboratory is rejected")
    void studentCannotReserveLaboratory() {
        assertThrows(IllegalArgumentException.class,
                () -> ResourceAccessRule.requireAllowed(Role.STUDENT, ResourceType.LABORATORY));
    }

    @Test
    @DisplayName("A student may reserve a study room")
    void studentMayReserveStudyRoom() {
        assertDoesNotThrow(() -> ResourceAccessRule.requireAllowed(Role.STUDENT, ResourceType.STUDY_ROOM));
    }

    @Test
    @DisplayName("Academic staff may reserve a laboratory")
    void academicStaffMayReserveLaboratory() {
        assertDoesNotThrow(() -> ResourceAccessRule.requireAllowed(Role.ACADEMIC_STAFF, ResourceType.LABORATORY));
    }

    @Test
    @DisplayName("The administrator may reserve a laboratory")
    void administratorMayReserveLaboratory() {
        assertDoesNotThrow(() -> ResourceAccessRule.requireAllowed(Role.ADMINISTRATOR, ResourceType.LABORATORY));
    }
}
