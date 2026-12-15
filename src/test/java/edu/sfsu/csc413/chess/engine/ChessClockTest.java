
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class ChessClockTest {

    private AtomicLong fakeTime;
    private ChessClock clock;

    @BeforeEach
    void setUp() {
        fakeTime = new AtomicLong(0);
        clock = new ChessClock(300, fakeTime::get);
    }

    private void advanceSeconds(long seconds) {
        fakeTime.addAndGet(seconds * 1_000_000_000L);
    }

    @Test
    void bothPlayersStartWithFiveMinutes() {
        assertEquals(300, clock.remainingSeconds(Color.WHITE));
        assertEquals(300, clock.remainingSeconds(Color.BLACK));
    }

    @Test
    void onlyWhiteClockRunsInitially() {
        clock.start(Color.WHITE);

        advanceSeconds(10);

        assertEquals(290, clock.remainingSeconds(Color.WHITE));
        assertEquals(300, clock.remainingSeconds(Color.BLACK));
    }

    @Test
    void legalMoveSwitchesClockToBlack() {
        clock.start(Color.WHITE);

        advanceSeconds(8);
        clock.switchTurn();

        advanceSeconds(12);

        assertEquals(292, clock.remainingSeconds(Color.WHITE));
        assertEquals(288, clock.remainingSeconds(Color.BLACK));
        assertEquals(Color.BLACK, clock.activePlayer());
    }

    @Test
    void clockSwitchesBackToWhite() {
        clock.start(Color.WHITE);

        advanceSeconds(8);
        clock.switchTurn();

        advanceSeconds(12);
        clock.switchTurn();

        advanceSeconds(5);

        assertEquals(287, clock.remainingSeconds(Color.WHITE));
        assertEquals(288, clock.remainingSeconds(Color.BLACK));
        assertEquals(Color.WHITE, clock.activePlayer());
    }

    @Test
    void stoppedClockDoesNotLoseTime() {
        clock.start(Color.WHITE);

        advanceSeconds(20);
        clock.stop();

        advanceSeconds(30);

        assertEquals(280, clock.remainingSeconds(Color.WHITE));
        assertEquals(300, clock.remainingSeconds(Color.BLACK));
        assertFalse(clock.isRunning());
    }

    @Test
    void remainingTimeNeverBecomesNegative() {
        clock.start(Color.WHITE);

        advanceSeconds(310);

        assertEquals(0, clock.remainingSeconds(Color.WHITE));
        assertTrue(clock.hasExpired(Color.WHITE));
    }

    @Test
    void inactivePlayerCannotLoseTime() {
        clock.start(Color.WHITE);

        advanceSeconds(60);

        assertEquals(240, clock.remainingSeconds(Color.WHITE));
        assertEquals(300, clock.remainingSeconds(Color.BLACK));
        assertFalse(clock.hasExpired(Color.BLACK));
    }

    @Test
    void clockFormatsTimeCorrectly() {
        clock.start(Color.WHITE);

        advanceSeconds(65);

        assertEquals("03:55", clock.formattedTime(Color.WHITE));
        assertEquals("05:00", clock.formattedTime(Color.BLACK));
    }
}
