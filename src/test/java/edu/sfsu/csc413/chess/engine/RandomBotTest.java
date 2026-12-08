package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomBotTest {

    @Test
    void choosesOnlyLegalMovesAcrossManyGames() {
        RandomBot bot = new RandomBot(new Random(413L));

        for (int gameNumber = 0; gameNumber < 100; gameNumber++) {
            Game game = new Game();
            for (int ply = 0; ply < 40 && !game.isGameOver(); ply++) {
                List<Move> legalMoves = game.legalMoves();
                Move chosen = bot.chooseMove(game).orElseThrow();
                assertTrue(legalMoves.contains(chosen),
                        "bot selected an illegal move in game " + gameNumber);
                game.play(chosen);
            }
        }
    }

    @Test
    void choosesOnlyLegalMovesAcrossManyPositions() {
        String[] positions = {
                "r3k2r/pppq1ppp/2npbn2/8/2BPP3/2N2N2/PPP2PPP/R2Q1RK1 w kq - 0 1",
                "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1",
                "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1",
                "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1",
                "r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1"
        };
        RandomBot bot = new RandomBot(new Random(914L));

        for (String position : positions) {
            Game game = Fen.load(position);
            bot.chooseMove(game).ifPresent(move ->
                    assertTrue(game.legalMoves().contains(move), position));
        }
    }

    @Test
    void choosingMoveDoesNotModifyGame() {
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

        assertTrue(new RandomBot(new Random(1L)).chooseMove(game).isPresent());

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
        assertTrue(new RandomBot(new Random(2L)).chooseMove(game).isEmpty());
    }

    @Test
    void seededGeneratorMakesSelectionReproducible() {
        Game first = new Game();
        Game second = new Game();
        ChessBot firstBot = new RandomBot(new Random(413L));
        ChessBot secondBot = new RandomBot(new Random(413L));

        for (int ply = 0; ply < 20; ply++) {
            Move firstMove = firstBot.chooseMove(first).orElseThrow();
            Move secondMove = secondBot.chooseMove(second).orElseThrow();
            assertEquals(firstMove.toString(), secondMove.toString());
            first.play(firstMove);
            second.play(secondMove);
        }
    }

    private static void play(Game game, String... notations) {
        for (String notation : notations) {
            game.play(game.findLegalMove(notation).orElseThrow());
        }
    }
}
