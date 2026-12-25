package edu.mcbu.srr.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.mcbu.srr.infrastructure.DirectoryFixtures;
import edu.mcbu.srr.infrastructure.ResourceJpaRepository;
import edu.mcbu.srr.infrastructure.UserJpaRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * SRR-35 / NFR-4, UR-6: every rejected reservation request returns a Turkish message that
 * names the broken rule. The cancellation messages are covered by {@code ReservationCancellationTest}.
 * <p>
 * Dates are computed from tomorrow in Europe/Istanbul, like {@code ReservationApiTest}; the
 * room and owner ids are used by this class only.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationErrorMessagesTest {

    private static final LocalDate TOMORROW = LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(1);
    private static final long ROOM = 3601L;
    private static final long OTHER_ROOM = 3602L;
    private static final long SEEDED_LABORATORY = 4L;
    /** Seeded academic staff (SeedData). */
    private static final long FIRST_STAFF = 2L;
    private static final long SECOND_STAFF = 3L;
    private static final long UNKNOWN_ID = 999_999L;
    private static final long STUDENT = 36001L;
    private static final long FIRST_IN_ROOM = 36002L;
    private static final long STUDENT_WITH_RESERVATION = 36003L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ResourceJpaRepository resources;

    @Autowired
    private UserJpaRepository users;

    @BeforeEach
    void saveRoomsAndStudents() {
        DirectoryFixtures.studyRooms(resources, ROOM, OTHER_ROOM);
        DirectoryFixtures.students(users, STUDENT, FIRST_IN_ROOM, STUDENT_WITH_RESERVATION);
    }

    static Stream<Arguments> brokenTimeRules() {
        return Stream.of(
                Arguments.of("SR-1 start after end", at(12, 0), at(10, 0),
                        "Başlangıç saati bitiş saatinden önce olmalıdır."),
                Arguments.of("SR-2 before opening", at(7, 0), at(9, 0),
                        "Rezervasyon aynı gün içinde 08:00–23:00 saatleri arasında olmalıdır."),
                Arguments.of("SR-3 longer than 4 hours", at(10, 0), at(15, 0),
                        "Rezervasyon en fazla 4 saat olabilir."),
                Arguments.of("SR-4 shorter than 1 hour", at(10, 0), at(10, 30),
                        "Rezervasyon en az 1 saat olmalıdır."),
                Arguments.of("SR-18 not on a half hour", at(10, 15), at(11, 15),
                        "Rezervasyon tam veya buçuklu saatlerde başlamalı ve bitmelidir."),
                Arguments.of("SR-5 in the past", at(10, 0).minusDays(2), at(11, 0).minusDays(2),
                        "Geçmiş bir saat için rezervasyon yapılamaz."),
                Arguments.of("SR-5 more than 7 days ahead", at(10, 0).plusDays(7), at(11, 0).plusDays(7),
                        "Rezervasyon en fazla 7 gün sonrası için yapılabilir."));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("brokenTimeRules")
    void namesTheBrokenTimeRuleInTurkish(String rule, LocalDateTime start, LocalDateTime end, String message)
            throws Exception {
        expectBadRequest(request(ROOM, STUDENT, start, end), message);
    }

    @Test
    void namesTheOccupiedTimeInTurkish() throws Exception {
        postReservation(request(OTHER_ROOM, FIRST_IN_ROOM, at(10, 0), at(12, 0)))
                .andExpect(status().isCreated());

        postReservation(request(OTHER_ROOM, STUDENT, at(11, 0), at(13, 0)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Seçilen yer 10:00–12:00 saatleri arasında dolu."));
    }

    /** SRR-32: the message must also fit a laboratory (review note on #52). */
    @Test
    void namesTheOccupiedTimeOfALaboratoryWithoutCallingItARoom() throws Exception {
        postReservation(request(SEEDED_LABORATORY, FIRST_STAFF, at(10, 0), at(12, 0)))
                .andExpect(status().isCreated());

        postReservation(request(SEEDED_LABORATORY, SECOND_STAFF, at(11, 0), at(13, 0)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Seçilen yer 10:00–12:00 saatleri arasında dolu."));
    }

    /** SRR-32: NFR-4 also covers cancellation requests (review note on #52). */
    @Test
    void namesTheMissingUserIdOfACancellation() throws Exception {
        mockMvc.perform(post("/api/reservations/{id}/cancel", 1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Eksik alan: userId"));
    }

    @Test
    void saysThatTheOwnerAlreadyHasAnActiveReservation() throws Exception {
        postReservation(request(ROOM, STUDENT_WITH_RESERVATION, at(14, 0), at(15, 0)))
                .andExpect(status().isCreated());

        expectBadRequest(request(ROOM, STUDENT_WITH_RESERVATION, at(16, 0), at(17, 0)),
                "Zaten aktif bir rezervasyonunuz var. Yeni rezervasyon için bitmesini bekleyin veya iptal edin.");
    }

    @Test
    void saysThatStudentsCannotReserveLaboratories() throws Exception {
        expectBadRequest(request(SEEDED_LABORATORY, STUDENT, at(10, 0), at(11, 0)),
                "Öğrenciler laboratuvar rezervasyonu yapamaz.");
    }

    @Test
    void saysThatTheResourceDoesNotExist() throws Exception {
        expectBadRequest(request(UNKNOWN_ID, STUDENT, at(10, 0), at(11, 0)), "Oda veya laboratuvar bulunamadı.");
    }

    @Test
    void saysThatTheUserDoesNotExist() throws Exception {
        expectBadRequest(request(ROOM, UNKNOWN_ID, at(10, 0), at(11, 0)), "Kullanıcı bulunamadı.");
    }

    @Test
    void namesTheMissingField() throws Exception {
        expectBadRequest("""
                {"ownerId": %d, "start": "%s", "end": "%s"}
                """.formatted(STUDENT, at(10, 0), at(11, 0)), "Eksik alan: resourceId");
    }

    @Test
    void saysThatTheRequestBodyIsMalformed() throws Exception {
        expectBadRequest("{", "İstek gövdesi eksik veya hatalı.");
    }

    private void expectBadRequest(String json, String message) throws Exception {
        postReservation(json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(message));
    }

    private ResultActions postReservation(String json) throws Exception {
        return mockMvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static LocalDateTime at(int hour, int minute) {
        return TOMORROW.atTime(hour, minute);
    }

    private static String request(long resourceId, long ownerId, LocalDateTime start, LocalDateTime end) {
        return """
                {"resourceId": %d, "ownerId": %d, "start": "%s", "end": "%s"}
                """.formatted(resourceId, ownerId, start, end);
    }
}
