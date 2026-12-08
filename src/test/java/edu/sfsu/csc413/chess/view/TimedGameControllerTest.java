
package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.ChessClock;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class TimedGameControllerTest {

    private AtomicLong fakeTime;
    private ChessClock clock;
    private Game game;
    private GameController controller;
    private TestView view;

    @BeforeEach
    void setUp() {

        fakeTime = new AtomicLong(0);

        clock = new ChessClock(300, fakeTime::get);

        game = new Game();

        view = new TestView();

        controller = new GameController(game, view, clock);

        controller.start();
    }

    private void advanceSeconds(long seconds) {

        fakeTime.addAndGet(seconds * 1_000_000_000L);
    }

    @Test
    void whiteClockStartsWhenGameStarts() {

        assertTrue(clock.isRunning());

        assertEquals(Color.WHITE, clock.activePlayer());

        advanceSeconds(10);

        assertEquals(290,
                clock.remainingSeconds(Color.WHITE));

        assertEquals(300,
                clock.remainingSeconds(Color.BLACK));
    }

    @Test
    void legalMoveSwitchesClock() {

        advanceSeconds(8);

        controller.handle(new PlayerAction.Move("e2e4"));

        assertEquals(Color.BLACK, game.sideToMove());

        assertEquals(Color.BLACK, clock.activePlayer());

        advanceSeconds(12);

        assertEquals(292,
                clock.remainingSeconds(Color.WHITE));

        assertEquals(288,
                clock.remainingSeconds(Color.BLACK));
    }

    @Test
    void twoLegalMovesSwitchClockBackToWhite() {

        advanceSeconds(8);

        controller.handle(new PlayerAction.Move("e2e4"));

        advanceSeconds(12);

        controller.handle(new PlayerAction.Move("e7e5"));

        assertEquals(Color.WHITE, game.sideToMove());

        assertEquals(Color.WHITE, clock.activePlayer());

        advanceSeconds(5);

        assertEquals(287,
                clock.remainingSeconds(Color.WHITE));

        assertEquals(288,
                clock.remainingSeconds(Color.BLACK));
    }

    @Test
    void illegalMoveDoesNotSwitchClock() {

        advanceSeconds(10);

        controller.handle(new PlayerAction.Move("e2e5"));

        assertEquals(Color.WHITE, game.sideToMove());

        assertEquals(Color.WHITE, clock.activePlayer());

        advanceSeconds(5);

        assertEquals(285,
                clock.remainingSeconds(Color.WHITE));

        assertEquals(300,
                clock.remainingSeconds(Color.BLACK));
    }

    @Test
    void expiredPlayerCannotMakeMove() {

        advanceSeconds(301);

        controller.handle(new PlayerAction.Move("e2e4"));

        assertEquals(Color.WHITE, game.sideToMove());

        assertTrue(clock.hasExpired(Color.WHITE));

        assertFalse(clock.isRunning());

        assertTrue(game.history().isEmpty());
    }

    @Test
    void quittingStopsBothClocks() {

        advanceSeconds(15);

        controller.handle(new PlayerAction.Quit());

        advanceSeconds(20);

        assertFalse(clock.isRunning());

        assertEquals(285,
                clock.remainingSeconds(Color.WHITE));

        assertEquals(300,
                clock.remainingSeconds(Color.BLACK));
    }

    @Test
    void checkmateStopsBothClocks() {

        controller.handle(new PlayerAction.Move("f2f3"));

        controller.handle(new PlayerAction.Move("e7e5"));

        controller.handle(new PlayerAction.Move("g2g4"));

        controller.handle(new PlayerAction.Move("d8h4"));

        assertTrue(game.isGameOver());

        assertFalse(clock.isRunning());

        long whiteTime = clock.remainingSeconds(Color.WHITE);

        long blackTime = clock.remainingSeconds(Color.BLACK);

        advanceSeconds(30);

        assertEquals(whiteTime,
                clock.remainingSeconds(Color.WHITE));

        assertEquals(blackTime,
                clock.remainingSeconds(Color.BLACK));
    }

    @Test
    void undoSynchronizesClockWithCurrentPlayer() {

        controller.handle(new PlayerAction.Move("e2e4"));

        assertEquals(Color.BLACK, clock.activePlayer());

        controller.handle(new PlayerAction.Undo());

        assertEquals(Color.WHITE, game.sideToMove());

        assertEquals(Color.WHITE, clock.activePlayer());

        assertTrue(clock.isRunning());
    }

    /**
     * A lightweight test view that avoids opening
     * an actual graphical window during testing.
     */
    private static class TestView implements BoardView {

        @Override
        public void render(Game game) {
        }

        @Override
        public void showMessage(String message) {
        }

        @Override
        public void start(GameController controller) {
        }
    }
}
