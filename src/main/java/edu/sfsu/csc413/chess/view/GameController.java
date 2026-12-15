package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.ChessBot;
import edu.sfsu.csc413.chess.engine.ChessClock;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.List;
import java.util.Optional;

/** Coordinates player actions, the chess engine, the view, and optional features. */
public class GameController {

    private final Game game;
    private final BoardView view;
    private final Optional<ChessBot> bot;
    private final ChessClock clock;
    private boolean quitRequested;
    private boolean botThinking;
    private boolean timeoutReached;

    public GameController(Game game, BoardView view) {
        this(game, view, null, null);
    }

    /** Creates a single-player controller. */
    public GameController(Game game, BoardView view, ChessBot bot) {
        this(game, view, bot, null);
    }

    /** Creates a timed multiplayer controller. */
    public GameController(Game game, BoardView view, ChessClock clock) {
        this(game, view, null, clock);
    }

    /** Creates a controller with optional single-player and clock features. */
    public GameController(Game game, BoardView view, ChessBot bot, ChessClock clock) {
        this.game = game;
        this.view = view;
        this.bot = Optional.ofNullable(bot);
        this.clock = clock;
    }

    public Game game() {
        return game;
    }

    /** True when a human may submit an action for the current turn. */
    public boolean isHumanTurn() {
        return bot.isEmpty() || (!botThinking && game.sideToMove() == Color.WHITE);
    }

    public ChessClock clock() {
        return clock;
    }

    public boolean isTimedGame() {
        return clock != null;
    }

    public void start() {
        view.showMessage("CHESS TIME");
        if (clock != null && !game.isGameOver()) clock.start(game.sideToMove());
        view.render(game);
        view.start(this);
    }

    public void runLoop() {
        while (!isGameFinished()) {
            if (checkTimeout()) break;
            handle(view.nextAction(game));
        }
    }

    public boolean checkTimeout() {
        if (timeoutReached) return true;
        if (clock == null || game.isGameOver() || quitRequested) return false;

        Color expiredPlayer = null;
        if (clock.hasExpired(Color.WHITE)) expiredPlayer = Color.WHITE;
        else if (clock.hasExpired(Color.BLACK)) expiredPlayer = Color.BLACK;

        if (expiredPlayer == null) return false;
        timeoutReached = true;
        clock.stop();
        view.showMessage(expiredPlayer + " ran out of time.");
        view.render(game);
        return true;
    }

    public boolean isGameFinished() {
        return quitRequested || timeoutReached || game.isGameOver();
    }

    public void handle(PlayerAction action) {
        if (action instanceof PlayerAction.Quit) {
            quitRequested = true;
            if (clock != null) clock.stop();
            view.showMessage("Goodbye.");
            view.close();
            return;
        }

        if (clock != null && (checkTimeout() || isGameFinished())) return;

        switch (action) {
            case PlayerAction.Move move -> handleMove(move);
            case PlayerAction.Undo ignored -> handleUndo();
            case PlayerAction.ShowMoves ignored -> showMoves();
            case PlayerAction.Quit ignored -> { }
        }
        finishAction();
    }

    private void handleMove(PlayerAction.Move move) {
        if (!isHumanTurn()) {
            view.showMessage("It is the computer's turn.");
            return;
        }

        String notation = move.notation();
        var legalMove = game.findLegalMove(notation);
        if (legalMove.isEmpty() && notation.length() == 4) {
            PieceType choice = view.promotionChoice(game);
            legalMove = game.findLegalMove(notation + Character.toLowerCase(choice.symbol()));
        }

        if (legalMove.isEmpty()) {
            view.showMessage("Not a legal move: '" + notation + "'.");
            return;
        }

        if (clock != null) {
            clock.stop();
            if (checkTimeout()) return;
        }

        game.play(legalMove.get());
        playBotIfNeeded();
        if (clock != null && !game.isGameOver()) clock.start(game.sideToMove());
    }

    private void handleUndo() {
        if (botThinking) {
            view.showMessage("The computer is thinking.");
            return;
        }
        if (game.undoLastMove().isEmpty()) {
            view.showMessage("Nothing to undo.");
            return;
        }
        if (bot.isPresent()) {
            game.undoLastMove();
            return;
        }
        if (clock != null) {
            clock.stop();
            if (checkTimeout()) return;
            if (!game.isGameOver()) clock.start(game.sideToMove());
        }
    }

    private void showMoves() {
        List<String> moves = game.legalMoves().stream()
                .map(Move::toString).sorted().toList();
        view.showMessage(moves.size() + " legal moves: " + String.join(" ", moves));
    }

    /** Requests the computer's move after a successful White move. */
    private void playBotIfNeeded() {
        if (bot.isEmpty() || game.isGameOver()
                || game.sideToMove() != Color.BLACK) return;

        botThinking = true;
        try {
            bot.orElseThrow().chooseMove(game).ifPresent(game::play);
        } catch (RuntimeException exception) {
            if (game.sideToMove() == Color.BLACK && !game.history().isEmpty()) {
                game.undoLastMove();
            }
            view.showMessage("Computer move failed.");
        } finally {
            botThinking = false;
        }
    }

    private void finishAction() {
        view.render(game);
        if (!game.isGameOver()) return;

        if (clock != null) clock.stop();
        if (game.status() == GameStatus.CHECKMATE) {
            view.showMessage("Checkmate. " + game.sideToMove().opposite() + " wins.");
        } else if (game.status() == GameStatus.STALEMATE) {
            view.showMessage("Stalemate. The game is a draw.");
        }
        if (clock == null) view.close();
    }
}
