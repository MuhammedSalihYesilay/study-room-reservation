package edu.mcbu.srr.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.domain.ReservationStatus;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * SRR-36 / SR-15, UR-1: GET /api/rooms/{roomId}/free-slots?date=... lists the free
 * intervals of one room between 08:00 and 23:00 on that day. Active reservations of the
 * room block their time; a cancelled reservation (SR-8) and other rooms do not.
 * <p>
 * Each test runs in a transaction that is rolled back, and the room ids are not used by
 * other API tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RoomFreeSlotsApiTest {

    private static final long ROOM = 21L;
    private static final long OTHER_ROOM = 22L;
    private static final LocalDate DAY = LocalDate.of(2026, 12, 24);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationJpaRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void listsTheFreeIntervalsAroundTheRoomsActiveReservation() throws Exception {
        save(ROOM, 201L, 10, 12);
        Long cancelledId = save(ROOM, 202L, 14, 15);
        save(OTHER_ROOM, 203L, 16, 17);
        entityManager.createQuery("update ReservationEntity r set r.status = :status where r.id = :id")
                .setParameter("status", ReservationStatus.CANCELLED)
                .setParameter("id", cancelledId)
                .executeUpdate();
        entityManager.clear();

        mockMvc.perform(get("/api/rooms/{roomId}/free-slots", ROOM).param("date", DAY.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value(21))
                .andExpect(jsonPath("$.date").value("2026-12-24"))
                .andExpect(jsonPath("$.freeSlots.length()").value(2))
                .andExpect(jsonPath("$.freeSlots[0].start").value("08:00"))
                .andExpect(jsonPath("$.freeSlots[0].end").value("10:00"))
                .andExpect(jsonPath("$.freeSlots[1].start").value("12:00"))
                .andExpect(jsonPath("$.freeSlots[1].end").value("23:00"));
    }

    @Test
    void returns400WhenTheDateIsMissing() throws Exception {
        mockMvc.perform(get("/api/rooms/{roomId}/free-slots", ROOM))
                .andExpect(status().isBadRequest());
    }

    private Long save(long room, long owner, int startHour, int endHour) {
        Reservation reservation = new Reservation(DAY.atTime(startHour, 0), DAY.atTime(endHour, 0));
        return repository.saveAndFlush(new ReservationEntity(reservation, room, owner)).getId();
    }
}
