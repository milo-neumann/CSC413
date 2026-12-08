package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;

/** Loads the board and side to move from a Forsyth-Edwards Notation string. */
public final class Fen {

    private Fen() {
    }

    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }

        String[] fields = fen.trim().split("\\s+");
        if (fields.length < 2) {
            throw new IllegalArgumentException("FEN needs a side-to-move field");
        }

        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException(
                    "Invalid FEN side to move: " + fields[1]);
        };

        return new Game(BoardFactory.fromFen(fen), sideToMove);
    }
}
