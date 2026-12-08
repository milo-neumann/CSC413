package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.List;
import java.util.ArrayList;

/**
 * Generates the moves a side may play in a given position.
 *
 * <p>This class exists because of a question no single piece can answer. A
 * piece knows how it moves; it does not know the rule that applies to every
 * piece at once: <strong>you may not leave your own king attacked.</strong>
 * That rule needs the whole board, and it arrives in M5. This week the class
 * is where the generation loop lives, moved out of {@code Game}, so that when
 * the rule arrives it has a home.
 *
 * <p>Notice what this class is not. It holds no state: no board, no side to
 * move, no history. Everything it needs arrives as a parameter, so its methods
 * are {@code static} and it cannot be instantiated. Ask it the same question
 * about the same board twice and you get the same answer.
 *
 * <p>Nothing outside the {@code engine} package needs this class. The view and
 * {@code Main} talk to {@link Game}, which decides what "legal" means. That is
 * why one of the two methods below has no access modifier.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Every move {@code color} may legally play in the given position.
     *
     * <p>At M4 this is {@link #pseudoLegalMoves} unfiltered: the right colour
     * and the right geometry. M5 adds the one global rule, king safety, here
     * and only here. {@code Game.legalMoves()} calls this and does not change
     * when it tightens.
     */
    public static List<Move> legalMoves(Board board, Color color) {
        return legalMoves(board, color, false, false, false, false);
    }

    public static List<Move> legalMoves(Board board, Color color,
                                        boolean whiteKingSide, boolean whiteQueenSide,
                                        boolean blackKingSide, boolean blackQueenSide) {
        return legalMoves(board, color, whiteKingSide, whiteQueenSide,
                blackKingSide, blackQueenSide, null);
    }

    public static List<Move> legalMoves(Board board, Color color,
                                        boolean whiteKingSide, boolean whiteQueenSide,
                                        boolean blackKingSide, boolean blackQueenSide,
                                        Position enPassantTarget) {
        List<Move> legal = new ArrayList<>();

        // M5: added checking for check before adding to legal moves
        for (Move move : pseudoLegalMoves(board, color,
                whiteKingSide, whiteQueenSide, blackKingSide, blackQueenSide,
                enPassantTarget)) {
            // try move
            board.apply(move);
            // test for check
            boolean inCheck = isInCheck(board, color);
            board.undo(move);

            if (!inCheck) {
                legal.add(move);
            }
        }

        return legal;
    }

    /**
     * Every geometrically possible move for {@code color}, king safety aside.
     *
     * <p>This is the loop from session 6 §3 and M3's {@code Game.legalMoves()},
     * moved here unchanged. Note how little it knows: it never asks what kind
     * of piece it is looking at. It asks each piece for its own moves.
     *
     * <p>Package-private on purpose. Only {@code Game} and this class's tests,
     * both in {@code engine}, may call it. A view that wants the moves asks
     * {@code Game}.
     */
    static List<Move> pseudoLegalMoves(Board board, Color color) {
        return pseudoLegalMoves(board, color, false, false, false, false);
    }

    static List<Move> pseudoLegalMoves(Board board, Color color,
                                       boolean whiteKingSide, boolean whiteQueenSide,
                                       boolean blackKingSide, boolean blackQueenSide) {
        return pseudoLegalMoves(board, color, whiteKingSide, whiteQueenSide,
                blackKingSide, blackQueenSide, null);
    }

    static List<Move> pseudoLegalMoves(Board board, Color color,
                                       boolean whiteKingSide, boolean whiteQueenSide,
                                       boolean blackKingSide, boolean blackQueenSide,
                                       Position enPassantTarget) {
        List<Move> moves = new ArrayList<>();

        for (Position from : board.positionsOf(color)) {
            moves.addAll(
                    board.pieceAt(from).pseudoLegalMoves(board, from)
            );
        }

        addCastlingMoves(moves, board, color,
                color == Color.WHITE ? whiteKingSide : blackKingSide,
                color == Color.WHITE ? whiteQueenSide : blackQueenSide);
        addEnPassantMoves(moves, board, color, enPassantTarget);

        return moves;
    }

    private static void addEnPassantMoves(List<Move> moves, Board board, Color color,
                                          Position target) {
        if (target == null) return;
        int dir = color.pawnDirection();
        for (Position from : board.positionsOf(color)) {
            if (board.pieceAt(from).type() != PieceType.PAWN
                    || target.rank() != from.rank() + dir
                    || !board.isEmpty(target)
                    || Math.abs(target.file() - from.file()) != 1) continue;

            Position capturedSquare = new Position(target.file(), from.rank());
            if (hasPiece(board, capturedSquare, color.opposite(), PieceType.PAWN)) {
                moves.add(Move.enPassant(from, target, board.pieceAt(from),
                        board.pieceAt(capturedSquare)));
            }
        }
    }

    private static void addCastlingMoves(List<Move> moves, Board board, Color color,
                                         boolean kingSide, boolean queenSide) {
        int rank = color == Color.WHITE ? 0 : 7;
        Position king = new Position(4, rank);
        if (!hasPiece(board, king, color, PieceType.KING) || isInCheck(board, color)) return;

        if (kingSide && canCastle(board, color, true)
                && safeKingStep(board, color, king, new Position(5, rank))) {
            moves.add(Move.quiet(king, new Position(6, rank), board.pieceAt(king)));
        }
        if (queenSide && canCastle(board, color, false)
                && safeKingStep(board, color, king, new Position(3, rank))) {
            moves.add(Move.quiet(king, new Position(2, rank), board.pieceAt(king)));
        }
    }

    private static boolean canCastle(Board board, Color color, boolean kingSide) {
        int rank = color == Color.WHITE ? 0 : 7;
        int rookFile = kingSide ? 7 : 0;
        if (!hasPiece(board, new Position(rookFile, rank), color, PieceType.ROOK)) return false;
        int firstEmptyFile = kingSide ? 5 : 1;
        int lastEmptyFile = kingSide ? 6 : 3;
        for (int file = firstEmptyFile; file <= lastEmptyFile; file++) {
            if (!board.isEmpty(new Position(file, rank))) return false;
        }
        return true;
    }

    private static boolean safeKingStep(Board board, Color color, Position from, Position to) {
        Move step = Move.quiet(from, to, board.pieceAt(from));
        board.apply(step);
        boolean safe = !isInCheck(board, color);
        board.undo(step);
        return safe;
    }

    private static boolean hasPiece(Board board, Position position, Color color, PieceType type) {
        return board.pieceAt(position) != null
                && board.pieceAt(position).color() == color
                && board.pieceAt(position).type() == type;
    }

    // determines if a piece is in danger within opponents next move
    public static boolean isAttacked(Board board, Position target, Color attacker) {

        for (Position from : board.positionsOf(attacker)) {
            if (board.pieceAt(from).attacks(board, from, target)) {
                return true;
            }
        }

        return false;
    }

    // finds king, determines if king isAttacked (in check)
    public static boolean isInCheck(Board board, Color color) {
        Position king = board.kingPosition(color);

        if (king == null) {
            return false;
        }

        return isAttacked(board, king, color.opposite());
    }

    public static GameStatus status(Board board, Color sideToMove) {
        boolean inCheck = isInCheck(board, sideToMove);
        boolean hasMoves = !legalMoves(board, sideToMove).isEmpty();

        if (!hasMoves) {
            if (inCheck) {
                return GameStatus.CHECKMATE;
            }
            return GameStatus.STALEMATE;
        }
        if (inCheck) {
            return GameStatus.CHECK;
        }

        return GameStatus.IN_PROGRESS;
    }
}
