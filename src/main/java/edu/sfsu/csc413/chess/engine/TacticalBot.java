package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

/** Selects a move by balancing its capture value against immediate risk. */
public final class TacticalBot implements ChessBot {

    private final RandomGenerator random;

    /** Creates a bot using the JDK's default random generator. */
    public TacticalBot() {
        this(RandomGenerator.getDefault());
    }

    /** Creates a bot using the supplied generator for reproducible choices. */
    public TacticalBot(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Optional<Move> chooseMove(Game game) {
        Objects.requireNonNull(game, "game");
        List<Move> legalMoves = game.legalMoves();
        if (legalMoves.isEmpty()) {
            return Optional.empty();
        }

        List<ScoredMove> scoredMoves = new ArrayList<>();
        int bestScore = Integer.MIN_VALUE;
        for (Move move : legalMoves) {
            int score = scoreAfterMove(game, move);
            scoredMoves.add(new ScoredMove(move, score));
            bestScore = Math.max(bestScore, score);
        }

        int selectedScore = bestScore;
        List<Move> bestMoves = scoredMoves.stream()
                .filter(scored -> scored.score() == selectedScore)
                .map(ScoredMove::move)
                .toList();
        return Optional.of(bestMoves.get(random.nextInt(bestMoves.size())));
    }

    private static int scoreAfterMove(Game game, Move move) {
        int capturedValue = move.isCapture() ? pieceValue(move.captured().type()) : 0;
        boolean applied = false;
        try {
            game.playUnchecked(move);
            applied = true;
            int opponentRisk = game.legalMoves().stream()
                    .filter(Move::isCapture)
                    .mapToInt(response -> pieceValue(response.captured().type()))
                    .max()
                    .orElse(0);
            return capturedValue - opponentRisk;
        } finally {
            if (applied) {
                game.undoLastMove();
            }
        }
    }

    private static int pieceValue(PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            // Legal chess moves never capture a king.
            case KING -> 0;
        };
    }

    private record ScoredMove(Move move, int score) {
    }
}
