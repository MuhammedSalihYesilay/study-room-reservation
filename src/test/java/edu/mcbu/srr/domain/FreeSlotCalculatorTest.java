package edu.mcbu.srr.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.mcbu.srr.domain.OverlapRule.TimeSlot;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * SRR-36 / SR-15: for a selected day, a room's free intervals between 08:00 and 23:00,
 * excluding its active reservations.
 */
class FreeSlotCalculatorTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 24);

    private final FreeSlotCalculator calculator = new FreeSlotCalculator();

    @Test
    void theWholeOpeningTimeIsFreeWithoutReservations() {
        assertEquals(List.of(slot(8, 0, 23, 0)),
                calculator.freeSlots(DAY, List.of()));
    }

    @Test
    void aReservationSplitsTheDayIntoTwoFreeIntervals() {
        assertEquals(List.of(slot(8, 0, 10, 0), slot(12, 0, 23, 0)),
                calculator.freeSlots(DAY, List.of(slot(10, 0, 12, 0))));
    }

    @Test
    void reservationsAtOpeningAndClosingLeaveOnlyTheMiddleFree() {
        assertEquals(List.of(slot(9, 0, 22, 0)),
                calculator.freeSlots(DAY, List.of(slot(22, 0, 23, 0), slot(8, 0, 9, 0))));
    }

    @Test
    void adjacentReservationsLeaveNoEmptyIntervalBetweenThem() {
        assertEquals(List.of(slot(8, 0, 10, 0), slot(12, 30, 23, 0)),
                calculator.freeSlots(DAY, List.of(slot(10, 0, 11, 0), slot(11, 0, 12, 30))));
    }

    @Test
    void freeIntervalsAreInTimeOrderWhenReservationsAreNot() {
        assertEquals(List.of(slot(8, 0, 9, 30), slot(11, 0, 15, 0), slot(16, 0, 23, 0)),
                calculator.freeSlots(DAY, List.of(slot(15, 0, 16, 0), slot(9, 30, 11, 0))));
    }

    @Test
    void reservationsOnAnotherDayDoNotCount() {
        LocalDate nextDay = DAY.plusDays(1);
        TimeSlot nextDayReservation = new TimeSlot(nextDay.atTime(10, 0), nextDay.atTime(12, 0));

        assertEquals(List.of(slot(8, 0, 23, 0)),
                calculator.freeSlots(DAY, List.of(nextDayReservation)));
    }

    @Test
    void aFullyBookedDayHasNoFreeInterval() {
        assertEquals(List.of(),
                calculator.freeSlots(DAY, List.of(
                        slot(8, 0, 12, 0), slot(12, 0, 16, 0), slot(16, 0, 20, 0), slot(20, 0, 23, 0))));
    }

    private static TimeSlot slot(int startHour, int startMinute, int endHour, int endMinute) {
        return new TimeSlot(DAY.atTime(startHour, startMinute), DAY.atTime(endHour, endMinute));
    }
}
