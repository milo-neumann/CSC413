
package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.ChessClock;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.view.BoardView;
import edu.sfsu.csc413.chess.view.ColoredTerminalView;
import edu.sfsu.csc413.chess.view.ConsoleView;
import edu.sfsu.csc413.chess.view.EmojiView;
import edu.sfsu.csc413.chess.view.GameController;
import edu.sfsu.csc413.chess.view.SwingView;

import javax.swing.SwingUtilities;

public final class Main {

    public static void main(String[] args) {

        Game game = new Game();

        BoardView view;

        // M9: Timed graphical chess mode.
        if (args.length > 0
                && args[0].equalsIgnoreCase("timed")) {

            long initialSeconds = 300;

            // Optional custom time control in seconds.
            if (args.length > 1) {

                try {

                    initialSeconds =
                            Long.parseLong(args[1]);

                    if (initialSeconds <= 0
                            || initialSeconds
                            > Long.MAX_VALUE / 1_000_000_000L) {

                        throw new NumberFormatException();
                    }

                } catch (NumberFormatException exception) {

                    System.err.println(
                            "Invalid time control. "
                                    + "Enter a valid positive "
                                    + "number of seconds."
                    );

                    return;
                }
            }

            ChessClock clock =
                    new ChessClock(initialSeconds);

            SwingUtilities.invokeLater(() -> {

                BoardView timedView = new SwingView();

                GameController controller =
                        new GameController(
                                game,
                                timedView,
                                clock
                        );

                controller.start();
            });

            return;
        }

        // Preserve Milo's original game modes.
        if (args.length > 0
                && args[0].equalsIgnoreCase("swing")) {

            view = new SwingView();

        } else if (args.length > 0
                && args[0].equalsIgnoreCase("colored")) {

            view = new ColoredTerminalView();

        } else if (args.length > 0
                && args[0].equalsIgnoreCase("emoji")) {

            view = new EmojiView();

        } else {

            view = new ConsoleView();
        }

        GameController controller =
                new GameController(game, view);

        controller.start();
    }

    private Main() {
    }
}
