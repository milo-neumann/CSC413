package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.engine.ChessBot;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Connects the player's decisions to the game: carry out what was asked, then
 * ask the view to redraw.
 *
 * <p>This is the C in MVC. It is the only class that knows about both the
 * {@link Game} and the {@link BoardView}. It holds no game state of its own:
 * the model owns the position, the view owns the display, and the controller
 * owns only the conversation between them.
 *
 * <p>When you are done, this class mentions no {@code Scanner}, no
 * {@code System.out}, no window, and none of the words "undo", "moves", or
 * "quit". Those belong to the view and to {@link PlayerAction#parse}.
 */
public class GameController {

    private final Game game;
    private final BoardView view;
    private final Optional<ChessBot> bot;
    private boolean quitRequested = false;
    private boolean botThinking = false;

    public GameController(Game game, BoardView view) {
        this(game, view, null);
    }

    /** Creates a controller with an optional computer opponent. */
    public GameController(Game game, BoardView view, ChessBot bot) {
        this.game = game;
        this.view = view;
        this.bot = Optional.ofNullable(bot);
    }

    /** The game being played, so a view can read it in order to draw it. */
    public Game game() {
        return game;
    }

    /** True when a human may submit an action for the current turn. */
    public boolean isHumanTurn() {
        return bot.isEmpty() || (!botThinking && game.sideToMove()
                == edu.sfsu.csc413.chess.model.Color.WHITE);
    }

    /**
     * Greets the player, draws the opening position, and hands control to the
     * view with {@link BoardView#start}.
     */
    public void start() {
        view.showMessage("CHESS TIME");
        view.render(game);
        view.start(this);
    }

    /**
     * The ask-and-handle loop, for views that can wait for input.
     *
     * <p>Asks the view for the next action and handles it, until the player
     * quits or the game is over. A console view calls this from its
     * {@code start}; an event-driven view never calls it.
     */
    public void runLoop() {
        while (!quitRequested && !game.isGameOver()) {
            PlayerAction action = view.nextAction(game);
            handle(action);
        }
    }

    /**
     * Carries out one player action and redraws.
     *
     * <p>Every route into the game goes through here: {@link #runLoop()} calls
     * it, and so will a button's click handler in M7. The handout lists what
     * each of the four actions does and what the player is told.
     */

    public void handle(PlayerAction action) {

        switch (action) {

            case PlayerAction.Move move -> {
                if (!isHumanTurn()) {
                    view.showMessage("It is the computer's turn.");
                    break;
                }
                String notation = move.notation();

                // Look for the requested move
                var legalMove = game.findLegalMove(notation);

                // Try promotion if the player entered only 4 characters
                if (legalMove.isEmpty() && notation.length() == 4) {
                    PieceType choice = view.promotionChoice(game);

                    String promotedNotation = notation
                            + Character.toLowerCase(choice.symbol());

                    legalMove = game.findLegalMove(promotedNotation);
                }

                if (legalMove.isPresent()) {
                    game.play(legalMove.get());
                    playBotIfNeeded();
                } else {
                    view.showMessage("Not a legal move: '" + notation + "'.");
                }
            }

            case PlayerAction.Undo undo -> {
                if (botThinking) {
                    view.showMessage("The computer is thinking.");
                } else if (game.undoLastMove().isEmpty()) {
                    view.showMessage("Nothing to undo.");
                } else if (bot.isPresent()) {
                    // In bot mode, undo a complete human/computer turn.
                    game.undoLastMove();
                }
            }

            case PlayerAction.ShowMoves showMoves -> {
                List<String> moves = game.legalMoves()
                        .stream()
                        .map(Move::toString)
                        .sorted()
                        .toList();

                view.showMessage(
                        moves.size() + " legal moves: "
                                + String.join(" ", moves)
                );
            }

            case PlayerAction.Quit quit -> {
                quitRequested = true;
                view.showMessage("Goodbye.");
                view.close();
                return;
            }
        }

        finishAction();
    }

    /** Requests the computer's move after a successful White move. */
    private void playBotIfNeeded() {
        if (bot.isEmpty() || game.isGameOver()
                || game.sideToMove() != edu.sfsu.csc413.chess.model.Color.BLACK) {
            return;
        }

        if (SwingUtilities.isEventDispatchThread()) {
            botThinking = true;
            ChessBot computer = bot.orElseThrow();
            CompletableFuture
                    .supplyAsync(() -> computer.chooseMove(game))
                    .thenAccept(choice -> SwingUtilities.invokeLater(() -> {
                        botThinking = false;
                        if (!quitRequested && !game.isGameOver()
                                && game.sideToMove()
                                == edu.sfsu.csc413.chess.model.Color.BLACK) {
                            choice.ifPresent(game::play);
                        }
                        finishAction();
                    }));
        } else {
            bot.orElseThrow().chooseMove(game).ifPresent(game::play);
        }
    }

    /** Redraws after an action and announces terminal game states. */
    private void finishAction() {
        // Redraw after every action except Quit.
        view.render(game);

        // Announce the result when the game ends.
        if (game.isGameOver()) {

            if (game.status() == GameStatus.CHECKMATE) {
                view.showMessage(
                        "Checkmate. " + game.sideToMove().opposite() + " wins."
                );
            } else if (game.status() == GameStatus.STALEMATE) {
                view.showMessage("Stalemate. The game is a draw.");
            }

            view.close();
        }
    }

}
