package edu.mcbu.srr.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.mcbu.srr.infrastructure.DirectoryFixtures;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import edu.mcbu.srr.infrastructure.ResourceJpaRepository;
import edu.mcbu.srr.infrastructure.UserJpaRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * SRR-11: POST /api/reservations creates a reservation through {@code ReservationService.book}
 * and reports missing fields and broken business rules as 400 Bad Request with a JSON message.
 * SRR-35: a request that loses the room slot to another reservation is a 409 Conflict instead
 * (Sprint 2 Review, decision 5).
 * <p>
 * Dates are computed from tomorrow in Europe/Istanbul so that the tests do not depend on a
 * fixed calendar day, and every test uses its own owner id.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationApiTest {

    private static final String URL = "/api/reservations";
    private static final LocalDate TOMORROW = LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(1);
    private static final int ROUNDS = 5;
    private static final long FIRST_ROOM = 3501L;
    private static final long FIRST_OWNER = 35001L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationJpaRepository repository;

    @Autowired
    private ResourceJpaRepository resources;

    @Autowired
    private UserJpaRepository users;

    /**
     * SRR-33: book only accepts rooms and users that exist. Rooms 1–3 are seeded study
     * rooms ({@code SeedData}); the owner ids of these tests are stored here.
     */
    @BeforeEach
    void saveOwners() {
        DirectoryFixtures.students(users, 101L, 102L, 103L, 104L, 105L, 106L, 107L, 108L);
    }

    @Test
    void createsReservationAndReturns201WithId() throws Exception {
        postReservation(body(1L, 101L, at(10), at(12)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void returns400WhenResourceIdIsMissing() throws Exception {
        String withoutResourceId = """
                {"ownerId": 102, "start": "%s", "end": "%s"}
                """.formatted(at(10), at(12));

        postReservation(withoutResourceId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", notNullValue()));
    }

    @Test
    void returns400WhenLongerThanFourHours() throws Exception {
        postReservation(body(1L, 103L, at(10), at(15)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", notNullValue()));
    }

    @Test
    void returns409WhenRoomSlotOverlaps() throws Exception {
        postReservation(body(2L, 104L, at(10), at(12)))
                .andExpect(status().isCreated());

        postReservation(body(2L, 105L, at(11), at(13)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("already has a reservation")));
    }

    /** SR-9, SC-2: the request that loses the slot gets the same answer as a later overlapping one. */
    @Test
    void returns409ToTheLoserOfTwoSimultaneousRequests() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int round = 0; round < ROUNDS; round++) {
                long room = FIRST_ROOM + round;
                long firstOwner = FIRST_OWNER + 2L * round;
                long secondOwner = firstOwner + 1;
                DirectoryFixtures.studyRooms(resources, room);
                DirectoryFixtures.students(users, firstOwner, secondOwner);
                CountDownLatch go = new CountDownLatch(1);

                Future<Integer> first = pool.submit(() -> statusAfter(go, room, firstOwner));
                Future<Integer> second = pool.submit(() -> statusAfter(go, room, secondOwner));
                go.countDown();

                List<Integer> statuses = Stream.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS))
                        .sorted()
                        .toList();
                assertEquals(List.of(201, 409), statuses, "HTTP statuses in round " + round);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /** SR-21 is a rule about the user, not a conflict over a room slot, so it stays 400. */
    @Test
    void returns400WhenOwnerAlreadyHasAnActiveReservation() throws Exception {
        postReservation(body(1L, 108L, at(14), at(15)))
                .andExpect(status().isCreated());

        postReservation(body(1L, 108L, at(16), at(17)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", notNullValue()));
    }

    @Test
    void returns400AndStoresNothingWhenStartIsOutsideBookingWindow() throws Exception {
        long countBefore = repository.count();
        LocalDate yesterday = TOMORROW.minusDays(2);
        LocalDate eightDaysAhead = TOMORROW.plusDays(7);

        postReservation(body(3L, 106L, yesterday.atTime(10, 0), yesterday.atTime(12, 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("past")));
        postReservation(body(3L, 107L, eightDaysAhead.atTime(10, 0), eightDaysAhead.atTime(12, 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("7 days ahead")));

        assertEquals(countBefore, repository.count());
    }

    private int statusAfter(CountDownLatch go, long room, long owner) throws Exception {
        go.await();
        return postReservation(body(room, owner, at(10), at(11))).andReturn().getResponse().getStatus();
    }

    private ResultActions postReservation(String json) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static LocalDateTime at(int hour) {
        return TOMORROW.atTime(LocalTime.of(hour, 0));
    }

    private static String body(long resourceId, long ownerId, LocalDateTime start, LocalDateTime end) {
        return """
                {"resourceId": %d, "ownerId": %d, "start": "%s", "end": "%s"}
                """.formatted(resourceId, ownerId, start, end);
    }
}
