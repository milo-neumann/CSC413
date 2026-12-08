package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

/** Counts leaf positions reached by legal move sequences. */
public final class Perft {

    private Perft() {
    }

    public static long count(Game game, int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }
        if (depth == 0) {
            return 1;
        }

        long nodes = 0;
        for (Move move : game.legalMoves()) {
            // The move came from legalMoves(); avoid regenerating that list in play().
            game.playUnchecked(move);
            nodes += count(game, depth - 1);
            game.undoLastMove();
        }
        return nodes;
    }
}
