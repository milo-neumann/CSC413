package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

/** Chooses the highest-value currently available capture. */
public final class GreedyBot implements ChessBot {

    private final RandomGenerator random;

    /** Creates a bot using the JDK's default random generator. */
    public GreedyBot() {
        this(RandomGenerator.getDefault());
    }

    /** Creates a bot using the supplied generator for reproducible choices. */
    public GreedyBot(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Optional<Move> chooseMove(Game game) {
        Objects.requireNonNull(game, "game");
        List<Move> legalMoves = game.legalMoves();
        if (legalMoves.isEmpty()) {
            return Optional.empty();
        }

        List<Move> captures = legalMoves.stream()
                .filter(Move::isCapture)
                .toList();
        if (captures.isEmpty()) {
            return Optional.of(randomMove(legalMoves));
        }

        int highestValue = captures.stream()
                .mapToInt(move -> capturedValue(move.captured().type()))
                .max()
                .orElseThrow();
        List<Move> highestValueCaptures = captures.stream()
                .filter(move -> capturedValue(move.captured().type()) == highestValue)
                .toList();
        return Optional.of(randomMove(highestValueCaptures));
    }

    private Move randomMove(List<Move> moves) {
        return moves.get(random.nextInt(moves.size()));
    }

    private static int capturedValue(PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            // Legal chess moves never capture a king.
            case KING -> 0;
        };
    }
}
