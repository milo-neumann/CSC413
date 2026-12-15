package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.ChessBot;
import edu.sfsu.csc413.chess.engine.ChessClock;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GreedyBot;
import edu.sfsu.csc413.chess.engine.RandomBot;
import edu.sfsu.csc413.chess.engine.StrategicBot;
import edu.sfsu.csc413.chess.engine.TacticalBot;
import edu.sfsu.csc413.chess.view.BoardView;
import edu.sfsu.csc413.chess.view.ColoredTerminalView;
import edu.sfsu.csc413.chess.view.ConsoleView;
import edu.sfsu.csc413.chess.view.EmojiView;
import edu.sfsu.csc413.chess.view.GameController;
import edu.sfsu.csc413.chess.view.SwingView;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.PrintStream;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        if (isTimedCommand(args)) {
            launchTimedGame(args);
            return;
        }

        String directBot = directBotName(args);
        boolean swing = isSwingCommand(args);

        if (swing) {
            Setup setup = directBot == null
                    ? chooseSwingSetup()
                    : new Setup(botFor(directBot), null);
            if (setup == null) return;
            launch(new Game(), new SwingView(), setup);
            return;
        }

        Scanner input = new Scanner(System.in);
        PrintStream output = System.out;
        BoardView view = terminalView(args, output, input);
        Setup setup = directBot == null
                ? chooseTerminalSetup(input, output)
                : new Setup(botFor(directBot), null);
        launch(new Game(), view, setup);
    }

    private static void launch(Game game, BoardView view, Setup setup) {
        new GameController(game, view, setup.bot(), setup.clock()).start();
    }

    private static void launchTimedGame(String[] args) {
        long seconds = args.length > 1 ? parseSeconds(args[1]) : 300;
        SwingUtilities.invokeLater(() -> {
            Game game = new Game();
            BoardView view = new SwingView();
            new GameController(game, view, new ChessClock(seconds)).start();
        });
    }

    private static BoardView terminalView(String[] args, PrintStream output, Scanner input) {
        if (hasArg(args, "colored")) return new ColoredTerminalView(output, input);
        if (hasArg(args, "emoji")) {
            return new EmojiView(output, input, edu.sfsu.csc413.chess.model.Color.WHITE);
        }
        return new ConsoleView(output, input, edu.sfsu.csc413.chess.model.Color.WHITE);
    }

    private static Setup chooseTerminalSetup(Scanner input, PrintStream output) {
        output.println("Choose game mode:");
        output.println("1) Single Player");
        output.println("2) Multiplayer");
        int mode = readChoice(input, output, 1, 2);
        if (mode == 1) {
            output.println("Choose computer opponent:");
            output.println("1) V1 Random");
            output.println("2) V2 Greedy");
            output.println("3) V3 Tactical");
            output.println("4) V4 Strategic");
            return new Setup(botFor(Integer.toString(readChoice(input, output, 1, 4))), null);
        }
        output.print("Initial time per player in seconds [300]: ");
        return new Setup(null, new ChessClock(readSeconds(input, output)));
    }

    private static Setup chooseSwingSetup() {
        final Setup[] selected = new Setup[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                Object[] modes = {"Single Player", "Multiplayer"};
                int mode = JOptionPane.showOptionDialog(null, "Choose game mode",
                        "CSC 413 Chess", JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE, null, modes, modes[0]);
                if (mode < 0) return;
                if (mode == 0) {
                    Object[] bots = {"V1 Random", "V2 Greedy", "V3 Tactical", "V4 Strategic"};
                    int bot = JOptionPane.showOptionDialog(null, "Choose computer opponent",
                            "CSC 413 Chess", JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE, null, bots, bots[0]);
                    if (bot >= 0) selected[0] = new Setup(botFor(Integer.toString(bot + 1)), null);
                } else {
                    String value = JOptionPane.showInputDialog(null,
                            "Initial time per player in seconds:", "300");
                    if (value != null) selected[0] = new Setup(null, new ChessClock(parseSeconds(value)));
                }
            });
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to open game setup dialog", exception);
        }
        return selected[0];
    }

    private static int readChoice(Scanner input, PrintStream output, int min, int max) {
        while (input.hasNextLine()) {
            try {
                int choice = Integer.parseInt(input.nextLine().trim());
                if (choice >= min && choice <= max) return choice;
            } catch (NumberFormatException ignored) {
                // Ask again below.
            }
            output.print("Please choose a number from " + min + " to " + max + ": ");
        }
        return min;
    }

    private static long readSeconds(Scanner input, PrintStream output) {
        if (!input.hasNextLine()) return 300;
        String value = input.nextLine().trim();
        if (value.isEmpty()) return 300;
        try {
            return parseSeconds(value);
        } catch (IllegalArgumentException exception) {
            output.println("Invalid time; using 300 seconds.");
            return 300;
        }
    }

    private static long parseSeconds(String value) {
        try {
            long seconds = Long.parseLong(value);
            if (seconds <= 0 || seconds > Long.MAX_VALUE / 1_000_000_000L) {
                throw new NumberFormatException();
            }
            return seconds;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Time must be a positive number of seconds", exception);
        }
    }

    private static ChessBot botFor(String name) {
        return switch (name.toLowerCase()) {
            case "1", "bot", "random" -> new RandomBot();
            case "2", "greedy" -> new GreedyBot();
            case "3", "tactical" -> new TacticalBot();
            case "4", "strategic" -> new StrategicBot();
            default -> throw new IllegalArgumentException("Unknown bot: " + name);
        };
    }

    private static String directBotName(String[] args) {
        if (args.length == 0) return null;
        String first = args[0].toLowerCase();
        if (first.equals("bot") || first.equals("swing-bot")) return "random";
        if (first.equals("greedy") || first.equals("swing-greedy")) return "greedy";
        if (first.equals("tactical") || first.equals("swing-tactical")) return "tactical";
        if (first.equals("strategic") || first.equals("swing-strategic")) return "strategic";
        if (first.equals("swing") && args.length > 1) {
            return switch (args[1].toLowerCase()) {
                case "bot", "random" -> "random";
                case "greedy" -> "greedy";
                case "tactical" -> "tactical";
                case "strategic" -> "strategic";
                default -> null;
            };
        }
        return null;
    }

    private static boolean isSwingCommand(String[] args) {
        if (args.length == 0) return false;
        String first = args[0].toLowerCase();
        return first.equals("swing")
                || first.equals("greedy")
                || first.equals("tactical")
                || first.equals("strategic")
                || first.startsWith("swing-");
    }

    private static boolean isTimedCommand(String[] args) {
        return args.length > 0 && args[0].equalsIgnoreCase("timed");
    }

    private static boolean hasArg(String[] args, String value) {
        for (String arg : args) if (arg.equalsIgnoreCase(value)) return true;
        return false;
    }

    private record Setup(ChessBot bot, ChessClock clock) {
    }

    private Main() {
    }
}
