package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/** Loads the board and side to move from a Forsyth-Edwards Notation string. */
public final class Fen {

    private Fen() {
    }

    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }

        String[] fields = fen.trim().split("\\s+");
        if (fields.length < 4) {
            throw new IllegalArgumentException("FEN needs side and castling fields");
        }

        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException(
                    "Invalid FEN side to move: " + fields[1]);
        };

        boolean whiteKingSide = false;
        boolean whiteQueenSide = false;
        boolean blackKingSide = false;
        boolean blackQueenSide = false;
        if (!fields[2].equals("-")) {
            for (char right : fields[2].toCharArray()) {
                switch (right) {
                    case 'K' -> whiteKingSide = true;
                    case 'Q' -> whiteQueenSide = true;
                    case 'k' -> blackKingSide = true;
                    case 'q' -> blackQueenSide = true;
                    default -> throw new IllegalArgumentException(
                            "Invalid FEN castling rights: " + fields[2]);
                }
            }
        }

        Position enPassantTarget = fields[3].equals("-")
                ? null : Position.parse(fields[3]);

        return new Game(BoardFactory.fromFen(fen), sideToMove,
                whiteKingSide, whiteQueenSide, blackKingSide, blackQueenSide,
                enPassantTarget);
    }
}
