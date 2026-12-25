package edu.mcbu.srr.api;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * SRR-47 / SR-15, UR-1: GET /api/rooms/free-slots?date=...&amp;userId=... lists every resource the
 * user may reserve with its free intervals between 08:00 and 23:00 on that day. A student sees
 * study rooms only; academic staff and the administrator also see laboratories (SR-10). Only
 * active reservations block a slot (SR-8).
 * <p>
 * The class uses its own database, so only the seeded resources (study rooms 1–3, laboratories
 * 4–5) and users ({@code SeedData}) and the reservations of each test are in it. Each test runs
 * in a transaction that is rolled back.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:allrooms;DB_CLOSE_DELAY=-1;MODE=PostgreSQL")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AllRoomsFreeSlotsApiTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 28);
    private static final long ADMINISTRATOR = 1L;
    private static final long ACADEMIC_STAFF = 2L;
    private static final long STUDENT = 4L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationJpaRepository repository;

    @Test
    void studentSeesOnlyTheStudyRoomsWithTheirFreeIntervals() throws Exception {
        save(1L, 5L, 10, 12);
        save(4L, 2L, 16, 17);

        freeSlots(STUDENT)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-12-28"))
                .andExpect(jsonPath("$.rooms.length()").value(3))
                .andExpect(jsonPath("$.rooms[*].roomId").value(contains(1, 2, 3)))
                .andExpect(jsonPath("$.rooms[*].type").value(
                        everyItem(is("STUDY_ROOM"))))
                .andExpect(jsonPath("$.rooms[0].name").value("Study Room 1"))
                .andExpect(jsonPath("$.rooms[0].freeSlots.length()").value(2))
                .andExpect(jsonPath("$.rooms[0].freeSlots[0].start").value("08:00"))
                .andExpect(jsonPath("$.rooms[0].freeSlots[0].end").value("10:00"))
                .andExpect(jsonPath("$.rooms[0].freeSlots[1].start").value("12:00"))
                .andExpect(jsonPath("$.rooms[0].freeSlots[1].end").value("23:00"))
                .andExpect(jsonPath("$.rooms[1].freeSlots.length()").value(1))
                .andExpect(jsonPath("$.rooms[1].freeSlots[0].start").value("08:00"))
                .andExpect(jsonPath("$.rooms[1].freeSlots[0].end").value("23:00"));
    }

    /** Academic staff and the administrator may reserve laboratories too (SR-10 v2). */
    @ParameterizedTest
    @ValueSource(longs = {ACADEMIC_STAFF, ADMINISTRATOR})
    void academicStaffAndAdministratorAlsoSeeTheLaboratories(long userId) throws Exception {
        save(4L, 2L, 16, 17);

        freeSlots(userId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms[*].roomId").value(contains(1, 2, 3, 4, 5)))
                .andExpect(jsonPath("$.rooms[3].name").value("Laboratory 1"))
                .andExpect(jsonPath("$.rooms[3].type").value("LABORATORY"))
                .andExpect(jsonPath("$.rooms[3].freeSlots.length()").value(2))
                .andExpect(jsonPath("$.rooms[3].freeSlots[0].end").value("16:00"))
                .andExpect(jsonPath("$.rooms[3].freeSlots[1].start").value("17:00"));
    }

    @Test
    void aCancelledReservationDoesNotBlockItsSlot() throws Exception {
        Long cancelled = save(2L, 6L, 14, 15);
        ReservationEntity row = repository.findById(cancelled).orElseThrow();
        row.cancel();
        repository.saveAndFlush(row);

        freeSlots(STUDENT)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms[1].roomId").value(2))
                .andExpect(jsonPath("$.rooms[1].freeSlots.length()").value(1))
                .andExpect(jsonPath("$.rooms[1].freeSlots[0].start").value("08:00"))
                .andExpect(jsonPath("$.rooms[1].freeSlots[0].end").value("23:00"));
    }

    @Test
    void returns400ForAnUnknownUser() throws Exception {
        freeSlots(999_999L)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Kullanıcı bulunamadı."));
    }

    @Test
    void returns400WhenTheDateIsMissing() throws Exception {
        mockMvc.perform(get("/api/rooms/free-slots").param("userId", String.valueOf(STUDENT)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Eksik alan: date"));
    }

    private ResultActions freeSlots(long userId) throws Exception {
        return mockMvc.perform(get("/api/rooms/free-slots")
                .param("date", DAY.toString())
                .param("userId", String.valueOf(userId)));
    }

    private Long save(long room, long owner, int startHour, int endHour) {
        Reservation reservation = new Reservation(DAY.atTime(startHour, 0), DAY.atTime(endHour, 0));
        return repository.saveAndFlush(new ReservationEntity(reservation, room, owner)).getId();
    }
}
