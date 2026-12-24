package edu.mcbu.srr.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.mcbu.srr.domain.ReservationStatus;
import edu.mcbu.srr.infrastructure.DirectoryFixtures;
import edu.mcbu.srr.infrastructure.ReservationJpaRepository;
import edu.mcbu.srr.infrastructure.ResourceJpaRepository;
import edu.mcbu.srr.infrastructure.UserJpaRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * SRR-21 / SR-9: when two requests for the same room and the same slot are processed at
 * the same time, at most one active reservation is created and the other request is
 * rejected (scenario SC-2; client feedback 2026-12-15: the first request gets the slot).
 * <p>
 * The test runs against the database with real transactions ({@code @SpringBootTest}, no
 * test transaction). Each round sends two requests from two threads that start together;
 * the rounds use their own room and owner ids so they do not affect each other or other
 * tests. Dates are computed from tomorrow in Europe/Istanbul, like {@code ReservationApiTest}.
 */
@SpringBootTest
@ActiveProfiles("test")
class ReservationConcurrencyTest {

    private static final int ROUNDS = 20;
    private static final long FIRST_ROOM = 2101L;
    private static final long FIRST_OWNER = 21001L;
    private static final LocalDate TOMORROW = LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(1);

    @Autowired
    private ReservationService service;

    @Autowired
    private ReservationJpaRepository repository;

    @Autowired
    private ResourceJpaRepository resources;

    @Autowired
    private UserJpaRepository users;

    @Test
    void twoSimultaneousRequestsForTheSameSlotCreateOnlyOneReservation() throws Exception {
        LocalDateTime start = TOMORROW.atTime(10, 0);
        LocalDateTime end = TOMORROW.atTime(11, 0);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int round = 0; round < ROUNDS; round++) {
                long room = FIRST_ROOM + round;
                long firstOwner = FIRST_OWNER + 2L * round;
                long secondOwner = firstOwner + 1;
                // SRR-33: book only accepts rooms and users that exist.
                DirectoryFixtures.studyRooms(resources, room);
                DirectoryFixtures.students(users, firstOwner, secondOwner);
                CountDownLatch go = new CountDownLatch(1);

                List<Future<Long>> calls = new ArrayList<>();
                calls.add(pool.submit(() -> {
                    go.await();
                    return service.book(room, firstOwner, start, end);
                }));
                calls.add(pool.submit(() -> {
                    go.await();
                    return service.book(room, secondOwner, start, end);
                }));
                go.countDown();

                int accepted = 0;
                int rejected = 0;
                for (Future<Long> call : calls) {
                    try {
                        call.get(10, TimeUnit.SECONDS);
                        accepted++;
                    } catch (java.util.concurrent.ExecutionException e) {
                        rejected++;
                    }
                }
                int activeRows = repository.findByResourceIdAndStatus(room, ReservationStatus.ACTIVE).size();
                int finalAccepted = accepted;
                int finalRejected = rejected;
                int finalRound = round;
                assertAll("round " + finalRound + " (room " + room + ")",
                        () -> assertEquals(1, activeRows, "active reservations stored for the slot"),
                        () -> assertEquals(1, finalAccepted, "accepted requests"),
                        () -> assertEquals(1, finalRejected, "rejected requests"));
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
