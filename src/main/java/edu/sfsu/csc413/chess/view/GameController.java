
package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.ChessClock;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.List;

/**
 * Coordinates player actions, the chess engine,
 * the view, and optional chess clock.
 */
public class GameController {

    private final Game game;
    private final BoardView view;

    // M9: Optional chess clock.
    private final ChessClock clock;

    private boolean quitRequested = false;
    private boolean timeoutReached = false;

    /**
     * Existing constructor for untimed games.
     */
    public GameController(Game game, BoardView view) {
        this(game, view, null);
    }

    /**
     * M9: Constructor for timed games.
     */
    public GameController(
            Game game,
            BoardView view,
            ChessClock clock
    ) {
        this.game = game;
        this.view = view;
        this.clock = clock;
    }

    public Game game() {
        return game;
    }

    /**
     * M9: Gives the view access to the clock.
     * Returns null for untimed games.
     */
    public ChessClock clock() {
        return clock;
    }

    /**
     * M9: Indicates whether timing is enabled.
     */
    public boolean isTimedGame() {
        return clock != null;
    }

    /**
     * Starts the game and its optional clock.
     */
    public void start() {

        view.showMessage("CHESS TIME");

        if (clock != null && !game.isGameOver()) {
            clock.start(game.sideToMove());
        }

        view.render(game);
        view.start(this);
    }

    /**
     * Input loop for non-event-driven views.
     */
    public void runLoop() {

        while (!quitRequested
                && !game.isGameOver()
                && !timeoutReached) {

            if (checkTimeout()) {
                break;
            }

            PlayerAction action = view.nextAction(game);
            handle(action);
        }
    }

    /**
     * M9: Checks whether a player has exhausted
     * their allocated time.
     *
     * Returns true if the timed game has ended.
     */
    public boolean checkTimeout() {

        if (timeoutReached) {
            return true;
        }

        if (clock == null
                || game.isGameOver()
                || quitRequested) {
            return false;
        }

        Color expiredPlayer = null;

        if (clock.hasExpired(Color.WHITE)) {
            expiredPlayer = Color.WHITE;
        } else if (clock.hasExpired(Color.BLACK)) {
            expiredPlayer = Color.BLACK;
        }

        if (expiredPlayer != null) {

            timeoutReached = true;

            clock.stop();

            view.showMessage(
                    expiredPlayer + " ran out of time."
            );

            view.render(game);

            return true;
        }

        return false;
    }

    /**
     * Indicates whether gameplay has ended.
     * Includes timeout in addition to engine status.
     */
    public boolean isGameFinished() {
        return quitRequested
                || timeoutReached
                || game.isGameOver();
    }

    /**
     * Carries out a player action and redraws the view.
     */
    public void handle(PlayerAction action) {

        // M9: Quit must remain available after timeout.
        if (action instanceof PlayerAction.Quit) {

            quitRequested = true;

            if (clock != null) {
                clock.stop();
            }

            view.showMessage("Goodbye.");
            view.close();

            return;
        }

        // M9: Prevent further timed gameplay after expiry.
        if (clock != null) {

            if (checkTimeout() || isGameFinished()) {
                return;
            }
        }

        switch (action) {

            case PlayerAction.Move move -> {

                String notation = move.notation();

                // Preserve existing legal-move lookup.
                var legalMove = game.findLegalMove(notation);

                // Preserve existing promotion behavior.
                if (legalMove.isEmpty()
                        && notation.length() == 4) {

                    PieceType choice =
                            view.promotionChoice(game);

                    String promotedNotation =
                            notation
                                    + Character.toLowerCase(
                                    choice.symbol()
                            );

                    legalMove =
                            game.findLegalMove(
                                    promotedNotation
                            );
                }

                if (legalMove.isPresent()) {

                    // M9: Settle elapsed time before
                    // committing an accepted move.
                    if (clock != null) {

                        clock.stop();

                        if (checkTimeout()) {
                            return;
                        }
                    }

                    // Execute the legal move.
                    game.play(legalMove.get());

                    // M9: Start the opponent's clock
                    // unless the move ended the game.
                    if (clock != null
                            && !game.isGameOver()) {

                        clock.start(game.sideToMove());
                    }

                } else {

                    // An illegal move does not
                    // switch the active clock.
                    view.showMessage(
                            "Not a legal move: '"
                                    + notation + "'."
                    );
                }
            }

            case PlayerAction.Undo undo -> {

                if (game.undoLastMove().isEmpty()) {

                    view.showMessage("Nothing to undo.");

                } else if (clock != null) {

                    // M9: Synchronize the active clock
                    // with the restored side to move.
                    clock.stop();

                    if (checkTimeout()) {
                        return;
                    }

                    if (!game.isGameOver()) {
                        clock.start(game.sideToMove());
                    }
                }
            }

            case PlayerAction.ShowMoves showMoves -> {

                List<String> moves = game.legalMoves()
                        .stream()
                        .map(Move::toString)
                        .sorted()
                        .toList();

                view.showMessage(
                        moves.size()
                                + " legal moves: "
                                + String.join(" ", moves)
                );
            }

            case PlayerAction.Quit quit -> {
                // Already handled above.
            }
        }

        // Preserve existing redraw behavior.
        view.render(game);

        // Stop timing when the chess engine ends the game.
        if (game.isGameOver()) {

            if (clock != null) {
                clock.stop();
            }

            if (game.status() == GameStatus.CHECKMATE) {

                view.showMessage(
                        "Checkmate. "
                                + game.sideToMove().opposite()
                                + " wins."
                );

            } else if (
                    game.status() == GameStatus.STALEMATE
            ) {

                view.showMessage(
                        "Stalemate. The game is a draw."
                );
            }

            // Preserve closing behavior for existing
            // untimed games. Keep timed results visible.
            if (clock == null) {
                view.close();
            }
        }
    }
}
