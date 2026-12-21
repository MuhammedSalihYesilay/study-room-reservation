package edu.mcbu.srr.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CancellationRuleTest {

    private final CancellationRule rule = new CancellationRule();
    private final LocalDateTime start = LocalDateTime.of(2026, 12, 24, 10, 0);

    @Test
    void ownerWithFortyFiveMinutesOfNoticeIsAllowed() {
        assertDoesNotThrow(() -> rule.requireAllowed(7, 7, start, start.minusMinutes(45)));
    }

    @Test
    void ownerWithTwentyMinutesOfNoticeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> rule.requireAllowed(7, 7, start, start.minusMinutes(20)));
    }

    @Test
    void oneSecondPastTheCutoffIsTooLate() {
        assertThrows(IllegalArgumentException.class,
                () -> rule.requireAllowed(7, 7, start, start.minusMinutes(30).plusSeconds(1)));
    }
}
