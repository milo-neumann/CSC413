package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrategicBotTest {

    @Test
    void anticipatesAnOpponentRecapture() {
        Game game = Fen.load("4q2k/8/8/4p3/4R3/8/8/K7 w - - 0 1");
        Move chosen = new StrategicBot(3, 50_000, new Random(1)).chooseMove(game).orElseThrow();
        assertFalse(chosen.toString().equals("e4e5"));
    }

    @Test
    void avoidsCaptureWithGreaterMaterialLoss() {
        Game game = Fen.load("4r2k/8/8/3p4/3Q4/8/8/K7 w - - 0 1");
        Move chosen = new StrategicBot(3, 50_000, new Random(2)).chooseMove(game).orElseThrow();
        assertFalse(chosen.toString().equals("d4d5"));
    }

    @Test
    void recognizesFavorableFollowUpCapture() {
        Game game = Fen.load("4k3/8/8/3q4/2B5/8/8/K7 w - - 0 1");
        Move chosen = new StrategicBot(3, 50_000, new Random(3)).chooseMove(game).orElseThrow();
        assertEquals("c4d5", chosen.toString());
    }

    @Test
    void findsCheckmateInOne() {
        Game game = Fen.load("7k/6pp/5Q2/8/8/8/6PP/6K1 w - - 0 1");
        Move chosen = new StrategicBot(3, 50_000, new Random(4)).chooseMove(game).orElseThrow();
        game.play(chosen);
        assertEquals(GameStatus.CHECKMATE, game.status());
    }

    @Test
    void selectsOnlyLegalMoves() {
        Game game = new Game();
        Move chosen = new StrategicBot(3, 1_000, new Random(5)).chooseMove(game).orElseThrow();
        assertTrue(game.legalMoves().contains(chosen));
    }

    @Test
    void respectsDepthAndNodeBudget() {
        StrategicBot bot = new StrategicBot(1, 7, new Random(6));
        bot.chooseMove(new Game());
        assertEquals(1, bot.searchDepth());
        assertTrue(bot.nodesSearched() <= 7);
    }

    @Test
    void selectionLeavesAllGameStateUnchanged() {
        Game game = Fen.load("r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 0 1");
        String board = game.board().toString();
        List<Move> history = game.history();
        Color side = game.sideToMove();
        String enPassant = game.enPassantTarget().map(Object::toString).orElse("-");
        new StrategicBot(3, 10_000, new Random(7)).chooseMove(game);
        assertEquals(board, game.board().toString());
        assertEquals(history, game.history());
        assertEquals(side, game.sideToMove());
        assertEquals(enPassant, game.enPassantTarget().map(Object::toString).orElse("-"));
        assertTrue(game.canCastleKingSide(Color.WHITE));
        assertTrue(game.canCastleQueenSide(Color.WHITE));
        assertTrue(game.canCastleKingSide(Color.BLACK));
        assertTrue(game.canCastleQueenSide(Color.BLACK));
    }

    @Test
    void handlesPositionsWithNoLegalMoves() {
        Game game = new Game();
        play(game, "f2f3", "e7e5", "g2g4", "d8h4");
        assertTrue(new StrategicBot(new Random(8)).chooseMove(game).isEmpty());
    }

    private static void play(Game game, String... moves) {
        for (String notation : moves) game.play(game.findLegalMove(notation).orElseThrow());
    }
}
