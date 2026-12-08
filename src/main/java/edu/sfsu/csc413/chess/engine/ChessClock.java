
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;

import java.util.Locale;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * Manages the remaining time of both chess players.
 * Only the active player's clock counts down.
 */
public final class ChessClock {

    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private final LongSupplier timeSource;

    private long whiteRemaining;
    private long blackRemaining;

    private Color activePlayer;
    private long lastUpdate;
    private boolean running;

    /**
     * Creates a clock using the actual system time source.
     */
    public ChessClock(long initialSeconds) {
        this(initialSeconds, System::nanoTime);
    }

    /**
     * Creates a clock with an injectable time source.
     * This allows deterministic unit testing.
     */
    public ChessClock(long initialSeconds, LongSupplier timeSource) {

        if (initialSeconds <= 0) {
            throw new IllegalArgumentException(
                    "Initial time must be positive."
            );
        }

        this.timeSource = Objects.requireNonNull(timeSource);

        whiteRemaining = Math.multiplyExact(
                initialSeconds, NANOS_PER_SECOND
        );

        blackRemaining = whiteRemaining;

        running = false;
    }

    /**
     * Starts the clock for the specified player.
     */
    public void start(Color player) {

        Objects.requireNonNull(player);

        if (running) {
            throw new IllegalStateException(
                    "The clock is already running."
            );
        }

        if (whiteRemaining == 0 || blackRemaining == 0) {
            throw new IllegalStateException(
                    "Cannot start an expired clock."
            );
        }

        activePlayer = player;
        lastUpdate = timeSource.getAsLong();
        running = true;
    }

    /**
     * Deducts elapsed time from the currently active player.
     */
    private void update() {

        if (!running) {
            return;
        }

        long now = timeSource.getAsLong();
        long elapsed = Math.max(0, now - lastUpdate);

        if (activePlayer == Color.WHITE) {

            whiteRemaining = Math.max(
                    0, whiteRemaining - elapsed
            );

        } else {

            blackRemaining = Math.max(
                    0, blackRemaining - elapsed
            );
        }

        lastUpdate = now;

        if (whiteRemaining == 0 || blackRemaining == 0) {
            running = false;
        }
    }

    /**
     * Pauses the current player's clock and starts
     * the opponent's clock.
     */
    public void switchTurn() {

        update();

        if (!running) {
            return;
        }

        activePlayer = activePlayer.opposite();
    }

    /**
     * Stops the clock while preserving remaining time.
     */
    public void stop() {
        update();
        running = false;
    }

    /**
     * Returns the player's remaining time in seconds.
     * Partial seconds are rounded upward.
     */
    public long remainingSeconds(Color player) {

        Objects.requireNonNull(player);

        update();

        long remaining = player == Color.WHITE
                ? whiteRemaining
                : blackRemaining;

        long seconds = remaining / NANOS_PER_SECOND;

        if (remaining % NANOS_PER_SECOND != 0) {
            seconds++;
        }

        return seconds;
    }

    /**
     * Returns the currently selected player.
     * Use isRunning() to determine whether time is advancing.
     */
    public Color activePlayer() {
        update();
        return activePlayer;
    }

    /**
     * Returns whether the chess clock is running.
     */
    public boolean isRunning() {
        update();
        return running;
    }

    /**
     * Returns true when the specified player
     * has exhausted their allocated time.
     */
    public boolean hasExpired(Color player) {
        return remainingSeconds(player) == 0;
    }

    /**
     * Formats remaining time as MM:SS.
     */
    public String formattedTime(Color player) {

        long totalSeconds = remainingSeconds(player);

        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        return String.format(
                Locale.ROOT,
                "%02d:%02d",
                minutes,
                seconds
        );
    }
}
