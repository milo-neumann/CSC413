package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

/** A bot that chooses uniformly from the game's currently legal moves. */
public final class RandomBot implements ChessBot {

    private final RandomGenerator random;

    /** Creates a bot using the JDK's default random generator. */
    public RandomBot() {
        this(RandomGenerator.getDefault());
    }

    /** Creates a bot using the supplied generator, useful for reproducible tests. */
    public RandomBot(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Optional<Move> chooseMove(Game game) {
        Objects.requireNonNull(game, "game");
        List<Move> legalMoves = game.legalMoves();
        if (legalMoves.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(legalMoves.get(random.nextInt(legalMoves.size())));
    }
}
