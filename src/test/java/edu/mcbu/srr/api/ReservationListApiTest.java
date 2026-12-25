package edu.mcbu.srr.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * SRR-46 / SR-14, UR-5: the administrator lists all reservations; other users cannot.
 * <p>
 * The class uses its own database, and the list test checks only the rows it stored, so other
 * reservations cannot break it. The users are the seeded ones ({@code SeedData}).
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:list;DB_CLOSE_DELAY=-1;MODE=PostgreSQL")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationListApiTest {

    private static final LocalDateTime TEN = LocalDateTime.of(2026, 12, 28, 10, 0);
    private static final long ADMINISTRATOR = 1L;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ReservationJpaRepository repository;

    @AfterEach
    void clearReservations() {
        repository.deleteAll();
    }

    @Test
    void administratorSeesTheReservationsOfAllUsersInStartOrder() throws Exception {
        long later = store(TEN.plusHours(4), 4L, 2L, false);
        long cancelled = store(TEN.plusHours(2), 1L, 5L, true);
        long first = store(TEN, 1L, 4L, false);

        String body = list(ADMINISTRATOR)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        // Only the rows of this test, in the order of the answer: other rows do not matter.
        List<Map<String, Object>> rows = JsonPath.read(body,
                "$[?(@.id in [%d, %d, %d])]".formatted(first, cancelled, later));
        assertEquals(List.of(
                row(first, 1, 4, "2026-12-28T10:00:00", "2026-12-28T11:00:00", "ACTIVE"),
                row(cancelled, 1, 5, "2026-12-28T12:00:00", "2026-12-28T13:00:00", "CANCELLED"),
                row(later, 4, 2, "2026-12-28T14:00:00", "2026-12-28T15:00:00", "ACTIVE")),
                rows.stream().map(ReservationListApiTest::asText).toList());
    }

    /** Academic staff (2), a student (4) and an id that does not exist. */
    @ParameterizedTest
    @ValueSource(longs = {2L, 4L, 999_999L})
    void otherUsersCannotListAllReservations(long userId) throws Exception {
        list(userId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tüm rezervasyonları yalnızca yönetici görüntüleyebilir."));
    }

    private static String row(long id, long resourceId, long ownerId, String start, String end, String status) {
        return "id=%d resource=%d owner=%d %s/%s %s".formatted(id, resourceId, ownerId, start, end, status);
    }

    private static String asText(Map<String, Object> json) {
        return "id=%s resource=%s owner=%s %s/%s %s".formatted(json.get("id"), json.get("resourceId"),
                json.get("ownerId"), json.get("start"), json.get("end"), json.get("status"));
    }

    private ResultActions list(long userId) throws Exception {
        return mvc.perform(get("/api/reservations").param("userId", Long.toString(userId)));
    }

    private long store(LocalDateTime start, long resourceId, long ownerId, boolean cancelled) {
        ReservationEntity row = new ReservationEntity(new Reservation(start, start.plusHours(1)), resourceId, ownerId);
        if (cancelled) {
            row.cancel();
        }
        return repository.saveAndFlush(row).getId();
    }
}
