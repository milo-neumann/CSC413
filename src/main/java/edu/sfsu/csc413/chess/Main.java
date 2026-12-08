package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GreedyBot;
import edu.sfsu.csc413.chess.engine.RandomBot;
import edu.sfsu.csc413.chess.view.BoardView;
import edu.sfsu.csc413.chess.view.ColoredTerminalView;
import edu.sfsu.csc413.chess.view.ConsoleView;
import edu.sfsu.csc413.chess.view.EmojiView;
import edu.sfsu.csc413.chess.view.GameController;
import edu.sfsu.csc413.chess.view.SwingView;

public final class Main {

    public static void main(String[] args) {

        Game game = new Game();

        BoardView view;

        boolean swing = args.length > 0 && args[0].equalsIgnoreCase("swing");
        boolean swingBot = args.length > 0 && args[0].equalsIgnoreCase("swing-bot")
                || swing && args.length > 1 && args[1].equalsIgnoreCase("bot");
        boolean swingGreedy = args.length > 0
                && (args[0].equalsIgnoreCase("greedy")
                || args[0].equalsIgnoreCase("swing-greedy"))
                || swing && args.length > 1 && args[1].equalsIgnoreCase("greedy");

        if (swing || swingBot || swingGreedy) {
            view = new SwingView();
        } else if (args.length > 0 && args[0].equalsIgnoreCase("colored")) {
            view = new ColoredTerminalView();
        } else if (args.length > 0 && args[0].equalsIgnoreCase("emoji")) {
            view = new EmojiView();
        } else {
            view = new ConsoleView();
        }

        GameController controller = swingGreedy
                ? new GameController(game, view, new GreedyBot())
                : swingBot
                ? new GameController(game, view, new RandomBot())
                : new GameController(game, view);
        controller.start();
    }

    private Main() {
        // hm?
    }
}
