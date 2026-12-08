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

    @Test
    void startingPositionDepthOne() {
        assertEquals(20, Perft.count(Fen.load(START), 1));
    }

    @Test
    void startingPositionDepthTwo() {
        assertEquals(400, Perft.count(Fen.load(START), 2));
    }

    @Test
    void startingPositionDepthThree() {
        assertEquals(8902, Perft.count(Fen.load(START), 3));
    }

    @Test
    void startingPositionDepthFour() {
        assertEquals(197281, Perft.count(Fen.load(START), 4));
    }

    @Test
    void kiwipeteDepthOne() {
        assertEquals(48, Perft.count(Fen.load(KIWIPETE), 1));
    }

    @Test
    void kiwipeteDepthTwo() {
        assertEquals(2039, Perft.count(Fen.load(KIWIPETE), 2));
    }

    @Test
    void kiwipeteDepthThree() {
        assertEquals(97862, Perft.count(Fen.load(KIWIPETE), 3));
    }

    @Test
    void kiwipeteDepthFour() {
        assertEquals(4085603, Perft.count(Fen.load(KIWIPETE), 4));
    }

    @Test
    void positionThreeDepthOne() {
        assertEquals(14, Perft.count(Fen.load(POSITION_THREE), 1));
    }

    @Test
    void positionThreeDepthTwo() {
        assertEquals(191, Perft.count(Fen.load(POSITION_THREE), 2));
    }

    @Test
    void positionThreeDepthThree() {
        assertEquals(2812, Perft.count(Fen.load(POSITION_THREE), 3));
    }
}
