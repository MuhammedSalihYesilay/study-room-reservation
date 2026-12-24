package edu.mcbu.srr.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import java.time.LocalDateTime;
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
 * The class uses its own database, so the list contains only the rows of the test. The
 * users are the seeded ones ({@code SeedData}).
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

        list(ADMINISTRATOR)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id").value(first))
                .andExpect(jsonPath("$[0].resourceId").value(1))
                .andExpect(jsonPath("$[0].ownerId").value(4))
                .andExpect(jsonPath("$[0].start").value("2026-12-28T10:00:00"))
                .andExpect(jsonPath("$[0].end").value("2026-12-28T11:00:00"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[1].id").value(cancelled))
                .andExpect(jsonPath("$[1].status").value("CANCELLED"))
                .andExpect(jsonPath("$[2].id").value(later));
    }

    /** Academic staff (2), a student (4) and an id that does not exist. */
    @ParameterizedTest
    @ValueSource(longs = {2L, 4L, 999_999L})
    void otherUsersCannotListAllReservations(long userId) throws Exception {
        list(userId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tüm rezervasyonları yalnızca yönetici görüntüleyebilir."));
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
