package edu.mcbu.srr.infrastructure;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.domain.ReservationStatus;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * SRR-10: a valid reservation is saved to the database and can be read back
 * with the same resource, user, start, end and status.
 * Integration test against the H2 database of the {@code test} profile.
 */
@DataJpaTest
@ActiveProfiles("test")
class ReservationPersistenceTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 10, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 12, 10, 11, 0);
    private static final long RESOURCE_ID = 1L;
    private static final long OWNER_ID = 7L;

    @Autowired
    private ReservationJpaRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("A saved reservation is read back with the same resource, user, start, end and status")
    void savedReservationIsReadBackUnchanged() {
        Reservation reservation = new Reservation(START, END);

        Long id = repository.save(new ReservationEntity(reservation, RESOURCE_ID, OWNER_ID)).getId();
        entityManager.flush();
        entityManager.clear();

        ReservationEntity stored = repository.findById(id).orElseThrow();
        assertAll(
                () -> assertEquals(RESOURCE_ID, stored.getResourceId(), "resource"),
                () -> assertEquals(OWNER_ID, stored.getOwnerId(), "user"),
                () -> assertEquals(START, stored.getStartTime(), "start"),
                () -> assertEquals(END, stored.getEndTime(), "end"),
                () -> assertEquals(ReservationStatus.ACTIVE, stored.getStatus(), "status"));
    }
}
