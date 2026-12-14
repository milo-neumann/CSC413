package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TacticalBotTest {

    @Test
    void protectsQueenInsteadOfTakingLowValuePiece() {
        Game game = Fen.load("4r2k/8/8/2p5/3PQ3/8/8/K7 w - - 0 1");

        Move chosen = new TacticalBot(new Random(1L)).chooseMove(game).orElseThrow();

        assertFalse(chosen.toString().equals("d4c5"));
        assertEquals(edu.sfsu.csc413.chess.model.PieceType.QUEEN,
                chosen.moved().type());
    }

    @Test
    void acceptsFavorablePawnSacrificeForKnight() {
        Game game = Fen.load("7k/8/1p6/2n5/3P4/8/8/K7 w - - 0 1");

        Move chosen = new TacticalBot(new Random(2L)).chooseMove(game).orElseThrow();

        assertEquals("d4c5", chosen.toString());
        assertEquals(3, pieceValue(chosen.captured().type()));
    }

    @Test
    void avoidsExposingQueen() {
        Game game = Fen.load("4r2k/8/8/8/4Q3/8/8/K7 w - - 0 1");

        Move chosen = new TacticalBot(new Random(3L)).chooseMove(game).orElseThrow();

        assertEquals(edu.sfsu.csc413.chess.model.PieceType.QUEEN,
                chosen.moved().type());
    }

    @Test
    void capturesAttackerToRemoveThreat() {
        Game game = Fen.load("4r2k/8/8/8/4Q3/8/8/K7 w - - 0 1");

        Move chosen = new TacticalBot(new Random(4L)).chooseMove(game).orElseThrow();

        assertEquals("e4e8", chosen.toString());
        assertTrue(chosen.isCapture());
    }

    @Test
    void selectsOnlyLegalMoves() {
        Game game = Fen.load("4r2k/8/8/8/4Q3/8/8/K7 w - - 0 1");

        Move chosen = new TacticalBot(new Random(5L)).chooseMove(game).orElseThrow();

        assertTrue(game.legalMoves().contains(chosen));
    }

    @Test
    void selectionLeavesAllGameStateUnchanged() {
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

        new TacticalBot(new Random(6L)).chooseMove(game);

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
    void returnsNoMoveWhenNoLegalMovesExist() {
        Game game = new Game();
        play(game, "f2f3", "e7e5", "g2g4", "d8h4");

        assertTrue(new TacticalBot(new Random(7L)).chooseMove(game).isEmpty());
    }

    private static int pieceValue(edu.sfsu.csc413.chess.model.PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            case KING -> 0;
        };
    }

    private static void play(Game game, String... notations) {
        for (String notation : notations) {
            game.play(game.findLegalMove(notation).orElseThrow());
        }
    }
}
