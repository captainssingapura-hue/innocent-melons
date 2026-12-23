package melons.innocent.grounds.pieces;

import melons.innocent.grounds.real.Cut;
import melons.innocent.grounds.real.Valley;

/**
 * Where a piece is cut from: a spot of a real land chosen for what it tries. All so far are of the ground about the
 * village the mini map is of, so what is on one is what is on that map there. To have another, add it here.
 */
public enum Cutting {

    /** The hill behind the village, thick with trees, its slope turned north. */
    HILL("The wooded hill", -250, -500, 180),
    /** Fields and a few houses on level ground, a wood coming down to them, the river at one side. */
    EDGE("Fields and the wood's edge", 250, 250, 0),
    /** The village's own houses, close together, and the river before them, with hardly a tree. */
    FLOOR("The valley floor by the river", -500, 0, 180);

    private final String said;
    private final double east;
    private final double north;
    private final double facing;

    Cutting(final String said, final double east, final double north, final double facing) {
        this.facing = facing;
        this.said = said;
        this.east = east;
        this.north = north;
    }

    /** What it is called. */
    public String said() {
        return said;
    }

    /** Which way whoever looks at it faces to begin with, as a compass has it: up its slope, where it has one. */
    public double facing() {
        return facing;
    }

    /** What it is cut out of. */
    public Cut from() {
        return new Valley().village();
    }

    /** It, so many metres each way about its middle. */
    public Cut cut(final int metres) {
        return from().cut(said, east, north, metres, metres);
    }
}
