package edu.mcbu.srr.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.mcbu.srr.domain.Reservation;
import edu.mcbu.srr.domain.ReservationStatus;
import edu.mcbu.srr.infrastructure.ReservationEntity;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationCancellationTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 24, 10, 0);

    @TestConfiguration
    static class FixedTime {
        @Bean
        @Primary
        Clock cancellationClock() {
            ZoneId zone = ZoneId.of("Europe/Istanbul");
            return Clock.fixed(START.minusMinutes(30).atZone(zone).toInstant(), zone);
        }
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ReservationJpaRepository repository;

    private long reserve(LocalDateTime start) {
        Reservation slot = new Reservation(start, start.plusHours(1));
        return repository.saveAndFlush(new ReservationEntity(slot, 1L, 7L)).getId();
    }

    private ResultActions cancel(long id, long userId) throws Exception {
        return mvc.perform(post("/api/reservations/{id}/cancel", id)
                .param("userId", Long.toString(userId)));
    }

    @Test
    void ownerCanCancelExactlyThirtyMinutesBeforeStart() throws Exception {
        long id = reserve(START);
        cancel(id, 7L).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        assertEquals(ReservationStatus.CANCELLED, repository.findById(id).orElseThrow().getStatus());
    }
}
