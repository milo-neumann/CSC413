package edu.sfsu.csc413.chess.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PerftTest {

    private static final String START =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private static final String KIWIPETE =
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";
    private static final String POSITION_THREE =
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1";

    private static void assertPerft(String name, String fen, int depth, long expected) {
        System.out.printf("PERFT START %s depth=%d%n", name, depth);
        long started = System.nanoTime();
        long actual = Perft.count(Fen.load(fen), depth);
        long elapsedMillis = (System.nanoTime() - started) / 1_000_000;
        System.out.printf("PERFT END %s depth=%d expected=%d actual=%d timeMs=%d%n",
                name, depth, expected, actual, elapsedMillis);
        assertEquals(expected, actual);
    }

    @Test
    void startingPositionDepthOne() {
        assertPerft("start", START, 1, 20);
    }

    @Test
    void startingPositionDepthTwo() {
        assertPerft("start", START, 2, 400);
    }

    @Test
    void startingPositionDepthThree() {
        assertPerft("start", START, 3, 8902);
    }

    @Test
    void startingPositionDepthFour() {
        assertPerft("start", START, 4, 197281);
    }

    @Test
    void kiwipeteDepthOne() {
        assertPerft("kiwipete", KIWIPETE, 1, 48);
    }

    @Test
    void kiwipeteDepthTwo() {
        assertPerft("kiwipete", KIWIPETE, 2, 2039);
    }

    @Test
    void kiwipeteDepthThree() {
        assertPerft("kiwipete", KIWIPETE, 3, 97862);
    }

    @Test
    void kiwipeteDepthFour() {
        assertPerft("kiwipete", KIWIPETE, 4, 4085603);
    }

    @Test
    void positionThreeDepthOne() {
        assertPerft("position3", POSITION_THREE, 1, 14);
    }

    @Test
    void positionThreeDepthTwo() {
        assertPerft("position3", POSITION_THREE, 2, 191);
    }

    @Test
    void positionThreeDepthThree() {
        assertPerft("position3", POSITION_THREE, 3, 2812);
    }
}
