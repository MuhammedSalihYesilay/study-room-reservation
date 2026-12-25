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
import org.junit.jupiter.api.AfterEach;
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

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:cancel;DB_CLOSE_DELAY=-1;MODE=PostgreSQL")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationCancellationTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 24, 10, 0);
    /** Seeded users (SeedData). */
    private static final long ADMINISTRATOR = 1L;
    private static final long ACADEMIC_STAFF = 2L;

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

    @AfterEach
    void clearIsolatedReservations() {
        repository.deleteAll();
    }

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

    @Test
    void ownerCanCancelWithAmpleNoticeAndReuseTheSlot() throws Exception {
        LocalDateTime start = START.plusMinutes(30);
        long id = reserve(start);
        cancel(id, 7L).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        assertEquals(ReservationStatus.CANCELLED, repository.findById(id).orElseThrow().getStatus());
        mvc.perform(post("/api/reservations")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("""
                        {"resourceId":1,"ownerId":7,"start":"2026-12-24T10:30","end":"2026-12-24T11:30"}
                        """))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsAtStartAndKeepsTheReservationActive() throws Exception {
        long id = reserve(START.minusMinutes(30));
        cancel(id, 7L).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("İptal için başlangıca en az 30 dakika kalmalıdır."));
        assertEquals(ReservationStatus.ACTIVE, repository.findById(id).orElseThrow().getStatus());
    }

    @Test
    void anotherUserCannotCancelEvenWithEnoughNotice() throws Exception {
        long id = reserve(START.plusHours(2));
        cancel(id, 8L).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Sadece kendi rezervasyonunuzu iptal edebilirsiniz."));
        assertEquals(ReservationStatus.ACTIVE, repository.findById(id).orElseThrow().getStatus());
    }

    @Test
    void cannotCancelTwice() throws Exception {
        long id = reserve(START.plusHours(3));
        cancel(id, 7L).andExpect(status().isOk());
        cancel(id, 7L).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Rezervasyon zaten iptal edilmiş."));
        assertEquals(ReservationStatus.CANCELLED, repository.findById(id).orElseThrow().getStatus());
    }

    @Test
    void rejectsMissingReservation() throws Exception {
        cancel(Long.MAX_VALUE, 7L).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Rezervasyon bulunamadı."));
    }

    /** SRR-32 / SR-14: the 30-minute limit and the owner check do not apply to the administrator. */
    @Test
    void administratorCancelsAnotherUsersReservationAtItsStartTime() throws Exception {
        long id = reserve(START.minusMinutes(30));
        cancel(id, ADMINISTRATOR).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        assertEquals(ReservationStatus.CANCELLED, repository.findById(id).orElseThrow().getStatus());
    }

    @Test
    void administratorCancelsAReservationThatHasAlreadyStarted() throws Exception {
        long id = reserve(START.minusHours(1));
        cancel(id, ADMINISTRATOR).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        assertEquals(ReservationStatus.CANCELLED, repository.findById(id).orElseThrow().getStatus());
    }

    @Test
    void academicStaffCannotCancelAnotherUsersReservation() throws Exception {
        long id = reserve(START.plusHours(2));
        cancel(id, ACADEMIC_STAFF).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Sadece kendi rezervasyonunuzu iptal edebilirsiniz."));
        assertEquals(ReservationStatus.ACTIVE, repository.findById(id).orElseThrow().getStatus());
    }

    @Test
    void administratorCannotCancelACancelledReservation() throws Exception {
        long id = reserve(START.plusHours(3));
        cancel(id, 7L).andExpect(status().isOk());
        cancel(id, ADMINISTRATOR).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Rezervasyon zaten iptal edilmiş."));
    }
}
