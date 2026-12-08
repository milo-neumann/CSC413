package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GreedyBotTest {

    @Test
    void alwaysCapturesWhenCaptureIsAvailable() {
        Game game = Fen.load("4k3/8/8/8/3qR3/8/8/4K3 w - - 0 1");

        Move chosen = new GreedyBot(new Random(1L)).chooseMove(game).orElseThrow();

        assertTrue(chosen.isCapture());
        assertEquals("e4d4", chosen.toString());
    }

    @Test
    void prioritizesHigherValueCaptures() {
        Game game = Fen.load("4k3/8/8/8/3pRq2/8/8/4K3 w - - 0 1");

        Move chosen = new GreedyBot(new Random(1L)).chooseMove(game).orElseThrow();

        assertEquals("e4f4", chosen.toString());
        assertEquals(PieceType.QUEEN, chosen.captured().type());
    }

    @Test
    void choosesAmongEquallyValuableCaptures() {
        Game game = Fen.load("4k3/8/8/8/3rR1r1/8/8/4K3 w - - 0 1");
        Set<String> expected = Set.of("e4d4", "e4g4");

        Move chosen = new GreedyBot(new Random(2L)).chooseMove(game).orElseThrow();

        assertTrue(expected.contains(chosen.toString()));
        assertEquals(PieceType.ROOK, chosen.captured().type());
    }

    @Test
    void choosesLegalNormalMoveWhenNoCaptureExists() {
        Game game = new Game();

        Move chosen = new GreedyBot(new Random(3L)).chooseMove(game).orElseThrow();

        assertTrue(game.legalMoves().contains(chosen));
        assertFalse(chosen.isCapture());
    }

    @Test
    void doesNotChoosePinnedIllegalCapture() {
        Game game = Fen.load("4r1k1/8/8/8/8/8/4Rp2/4K3 w - - 0 1");

        Move chosen = new GreedyBot(new Random(4L)).chooseMove(game).orElseThrow();

        assertTrue(game.legalMoves().contains(chosen));
        assertFalse(chosen.toString().equals("e2f2"));
    }

    @Test
    void recognizesEnPassantAsPawnCapture() {
        Game game = Fen.load("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");

        Move chosen = new GreedyBot(new Random(5L)).chooseMove(game).orElseThrow();

        assertEquals("e5d6", chosen.toString());
        assertTrue(chosen.isCapture());
        assertTrue(chosen.isEnPassant());
        assertEquals(PieceType.PAWN, chosen.captured().type());
    }

    @Test
    void selectionDoesNotModifyGameState() {
        Game game = Fen.load(
                "r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 0 1");
        String boardBefore = game.board().toString();
        Color sideBefore = game.sideToMove();
        List<Move> historyBefore = game.history();
        Set<String> legalMovesBefore = game.legalMoves().stream()
                .map(Move::toString).collect(Collectors.toSet());
        boolean whiteKingSideBefore = game.canCastleKingSide(Color.WHITE);
        boolean whiteQueenSideBefore = game.canCastleQueenSide(Color.WHITE);
        boolean blackKingSideBefore = game.canCastleKingSide(Color.BLACK);
        boolean blackQueenSideBefore = game.canCastleQueenSide(Color.BLACK);
        String enPassantBefore = game.enPassantTarget().map(Object::toString).orElse("-");

        new GreedyBot(new Random(6L)).chooseMove(game);

        assertEquals(boardBefore, game.board().toString());
        assertEquals(sideBefore, game.sideToMove());
        assertEquals(historyBefore, game.history());
        assertEquals(legalMovesBefore, game.legalMoves().stream()
                .map(Move::toString).collect(Collectors.toSet()));
        assertEquals(whiteKingSideBefore, game.canCastleKingSide(Color.WHITE));
        assertEquals(whiteQueenSideBefore, game.canCastleQueenSide(Color.WHITE));
        assertEquals(blackKingSideBefore, game.canCastleKingSide(Color.BLACK));
        assertEquals(blackQueenSideBefore, game.canCastleQueenSide(Color.BLACK));
        assertEquals(enPassantBefore,
                game.enPassantTarget().map(Object::toString).orElse("-"));
    }

    @Test
    void returnsNoMoveWhenGameIsOver() {
        Game game = new Game();
        play(game, "f2f3", "e7e5", "g2g4", "d8h4");

        assertTrue(game.isGameOver());
        assertTrue(new GreedyBot(new Random(7L)).chooseMove(game).isEmpty());
    }

    private static void play(Game game, String... notations) {
        for (String notation : notations) {
            game.play(game.findLegalMove(notation).orElseThrow());
        }
    }
}
