package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

/** A three-ply minimax bot with TacticalBot-style safety evaluation. */
public final class StrategicBot implements ChessBot {

    public static final int DEFAULT_DEPTH = 3;
    public static final long DEFAULT_NODE_BUDGET = 5_000;

    private static final int MATERIAL_WEIGHT = 100;
    private static final int MATE_SCORE = 1_000_000;
    private static final int STALEMATE_SCORE = 0;

    private final int depth;
    private final long nodeBudget;
    private final RandomGenerator random;
    private long nodesSearched;
    private long nodesRemaining;

    public StrategicBot() {
        this(DEFAULT_DEPTH, DEFAULT_NODE_BUDGET, RandomGenerator.getDefault());
    }

    public StrategicBot(RandomGenerator random) {
        this(DEFAULT_DEPTH, DEFAULT_NODE_BUDGET, random);
    }

    public StrategicBot(int depth, long nodeBudget) {
        this(depth, nodeBudget, RandomGenerator.getDefault());
    }

    public StrategicBot(int depth, long nodeBudget, RandomGenerator random) {
        if (depth < 1) throw new IllegalArgumentException("depth must be positive");
        if (nodeBudget < 1) throw new IllegalArgumentException("nodeBudget must be positive");
        this.depth = depth;
        this.nodeBudget = nodeBudget;
        this.random = Objects.requireNonNull(random, "random");
    }

    public int searchDepth() {
        return depth;
    }

    public long nodeBudget() {
        return nodeBudget;
    }

    public long nodesSearched() {
        return nodesSearched;
    }

    @Override
    public Optional<Move> chooseMove(Game game) {
        Objects.requireNonNull(game, "game");
        List<Move> legalMoves = game.legalMoves();
        if (legalMoves.isEmpty()) return Optional.empty();

        Color rootColor = game.sideToMove();
        nodesSearched = 0;
        nodesRemaining = nodeBudget;
        List<ScoredMove> completed = new ArrayList<>();
        int bestScore = Integer.MIN_VALUE;

        for (Move move : legalMoves) {
            if (nodesRemaining == 0) break;
            boolean applied = false;
            try {
                game.playUnchecked(move);
                applied = true;
                int score = search(game, depth - 1, rootColor,
                        Integer.MIN_VALUE + 1, Integer.MAX_VALUE);
                completed.add(new ScoredMove(move, score));
                bestScore = Math.max(bestScore, score);
            } catch (BudgetExceeded ignored) {
                break;
            } finally {
                if (applied) game.undoLastMove();
            }
        }

        if (completed.isEmpty()) return Optional.of(legalMoves.get(0));
        int selectedScore = bestScore;
        List<Move> bestMoves = completed.stream()
                .filter(scored -> scored.score() == selectedScore)
                .map(ScoredMove::move)
                .toList();
        return Optional.of(bestMoves.get(random.nextInt(bestMoves.size())));
    }

    private int search(Game game, int remainingDepth, Color rootColor,
                       int alpha, int beta) {
        visitNode();
        List<Move> legalMoves = game.legalMoves();
        if (legalMoves.isEmpty() && MoveGenerator.isInCheck(game.board(), game.sideToMove())) {
            return game.sideToMove() == rootColor
                    ? -MATE_SCORE - remainingDepth : MATE_SCORE + remainingDepth;
        }
        if (legalMoves.isEmpty()) return STALEMATE_SCORE;
        if (remainingDepth == 0) return evaluate(game, rootColor);

        boolean maximizing = game.sideToMove() == rootColor;
        int best = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (Move move : legalMoves) {
            boolean applied = false;
            try {
                game.playUnchecked(move);
                applied = true;
                int score = search(game, remainingDepth - 1, rootColor, alpha, beta);
                if (maximizing) {
                    best = Math.max(best, score);
                    alpha = Math.max(alpha, best);
                } else {
                    best = Math.min(best, score);
                    beta = Math.min(beta, best);
                }
                if (beta <= alpha) break;
            } finally {
                if (applied) game.undoLastMove();
            }
        }
        return best;
    }

    private void visitNode() {
        if (nodesRemaining == 0) throw new BudgetExceeded();
        nodesRemaining--;
        nodesSearched++;
    }

    private static int evaluate(Game game, Color rootColor) {
        int material = material(game.board(), rootColor);
        int safety = safety(game.board(), rootColor);
        return material * MATERIAL_WEIGHT + safety;
    }

    private static int material(Board board, Color rootColor) {
        int score = 0;
        for (Color color : Color.values()) {
            int sign = color == rootColor ? 1 : -1;
            for (var position : board.positionsOf(color)) {
                score += sign * pieceValue(board.pieceAt(position).type());
            }
        }
        return score;
    }

    private static int safety(Board board, Color rootColor) {
        int score = 0;
        for (Color color : Color.values()) {
            int sign = color == rootColor ? 1 : -1;
            for (var position : board.positionsOf(color)) {
                PieceType type = board.pieceAt(position).type();
                int value = pieceValue(type);
                if (value > 0 && MoveGenerator.isAttacked(board, position, color.opposite())) {
                    score -= sign * value * 4;
                }
                if (value > 0 && MoveGenerator.isAttacked(board, position, color)) {
                    score += sign * value;
                }
            }
        }
        return score;
    }

    static int pieceValue(PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            case KING -> 0;
        };
    }

    private record ScoredMove(Move move, int score) {
    }

    private static final class BudgetExceeded extends RuntimeException {
    }
}
