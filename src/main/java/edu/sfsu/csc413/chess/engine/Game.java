package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.*;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} is built by composition: it <em>has</em> a board, a history,
 * and a side to move, and it owns all three. Nothing else holds them.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    private Color sideToMove;

    private boolean whiteKingSide;
    private boolean whiteQueenSide;
    private boolean blackKingSide;
    private boolean blackQueenSide;
    private Position enPassantTarget;
    private final List<CastlingRights> rightsHistory = new ArrayList<>();

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE, true, true, true, true, null);
    }

    /**
     * Starts a game from a given position — used by tests and FEN loading.
     */
    public Game(Board board, Color sideToMove) {
        this(board, sideToMove, false, false, false, false, null);
    }

    public Game(Board board, Color sideToMove,
                boolean whiteKingSide, boolean whiteQueenSide,
                boolean blackKingSide, boolean blackQueenSide) {
        this(board, sideToMove, whiteKingSide, whiteQueenSide,
                blackKingSide, blackQueenSide, null);
    }

    public Game(Board board, Color sideToMove,
                boolean whiteKingSide, boolean whiteQueenSide,
                boolean blackKingSide, boolean blackQueenSide,
                Position enPassantTarget) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.whiteKingSide = whiteKingSide;
        this.whiteQueenSide = whiteQueenSide;
        this.blackKingSide = blackKingSide;
        this.blackQueenSide = blackQueenSide;
        this.enPassantTarget = enPassantTarget;
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Every move the side to move may play right now.
     *
     * <p>At M3 "legal" means the right colour and the right geometry: every
     * pseudo-legal move of every piece belonging to {@link #sideToMove()}. King
     * safety arrives in M5 and tightens this method without changing its name
     * or its callers.
     */
    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(board, sideToMove,
                whiteKingSide, whiteQueenSide, blackKingSide, blackQueenSide,
                enPassantTarget);
    }

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        for (Move move : legalMoves()) {
            if (move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }

        return Optional.empty();
    }

    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */
    public void play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }

        playUnchecked(move);
    }

    /** Applies a move already selected from {@link #legalMoves()}. */
    void playUnchecked(Move move) {
        rightsHistory.add(new CastlingRights(
                whiteKingSide, whiteQueenSide, blackKingSide, blackQueenSide,
                enPassantTarget));
        board.apply(move);
        updateCastlingRights(move);
        updateEnPassantTarget(move);
        history.add(move);
        sideToMove = sideToMove.opposite();
    }

    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>Undo costs us almost nothing because {@link Move} already records what
     * was captured. In Week 10 this becomes the Command pattern proper.
     */
    public Optional<Move> undoLastMove() {
        if (history.isEmpty()) {
            return Optional.empty();
        }

        Move move = history.remove(history.size() - 1);

        board.undo(move);
        CastlingRights previous = rightsHistory.remove(rightsHistory.size() - 1);
        whiteKingSide = previous.whiteKingSide;
        whiteQueenSide = previous.whiteQueenSide;
        blackKingSide = previous.blackKingSide;
        blackQueenSide = previous.blackQueenSide;
        enPassantTarget = previous.enPassantTarget;
        sideToMove = sideToMove.opposite();

        return Optional.of(move);
    }

    public GameStatus status() {
        boolean inCheck = MoveGenerator.isInCheck(board, sideToMove);
        boolean hasMoves = !legalMoves().isEmpty();
        if (!hasMoves) {
            return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        }
        return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
    }

    public boolean isGameOver() {
        return status().isGameOver();
    }

    public boolean canCastleKingSide(Color color) {
        return color == Color.WHITE ? whiteKingSide : blackKingSide;
    }

    public boolean canCastleQueenSide(Color color) {
        return color == Color.WHITE ? whiteQueenSide : blackQueenSide;
    }

    public Optional<Position> enPassantTarget() {
        return Optional.ofNullable(enPassantTarget);
    }

    private void updateEnPassantTarget(Move move) {
        if (move.moved().type() == PieceType.PAWN
                && Math.abs(move.to().rank() - move.from().rank()) == 2) {
            enPassantTarget = new Position(
                    move.from().file(), (move.from().rank() + move.to().rank()) / 2);
        } else {
            enPassantTarget = null;
        }
    }

    private void updateCastlingRights(Move move) {
        Color color = move.moved().color();
        if (move.moved().type() == PieceType.KING) setCastlingRights(color, false, false);
        if (move.moved().type() == PieceType.ROOK) removeRookRight(color, move.from());
        if (move.captured() != null && move.captured().type() == PieceType.ROOK) {
            removeRookRight(move.captured().color(), move.to());
        }
    }

    private void removeRookRight(Color color, Position square) {
        if (square.equals(homeRook(color, true))) setKingSide(color, false);
        else if (square.equals(homeRook(color, false))) setQueenSide(color, false);
    }

    private static Position homeRook(Color color, boolean kingSide) {
        return new Position(kingSide ? 7 : 0, color == Color.WHITE ? 0 : 7);
    }

    private void setCastlingRights(Color color, boolean kingSide, boolean queenSide) {
        if (color == Color.WHITE) {
            whiteKingSide = kingSide;
            whiteQueenSide = queenSide;
        } else {
            blackKingSide = kingSide;
            blackQueenSide = queenSide;
        }
    }

    private void setKingSide(Color color, boolean value) {
        if (color == Color.WHITE) whiteKingSide = value;
        else blackKingSide = value;
    }

    private void setQueenSide(Color color, boolean value) {
        if (color == Color.WHITE) whiteQueenSide = value;
        else blackQueenSide = value;
    }

    private record CastlingRights(boolean whiteKingSide, boolean whiteQueenSide,
                                  boolean blackKingSide, boolean blackQueenSide,
                                  Position enPassantTarget) {
    }
}
