package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.Optional;

/** Selects a move for a game without applying it. */
public interface ChessBot {

    /**
     * Chooses one currently legal move, if one exists.
     *
     * @param game the game from which to select
     * @return a selected legal move, or empty when no legal move exists
     */
    Optional<Move> chooseMove(Game game);
}
