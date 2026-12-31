package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Dial;

/**
 * How far off a land's woods are trees, each drawn, and not one surface as high as their tops: a slider in the window
 * of any land that knows its woods, or {@code -Dland.trees=<metres>} to begin with. It says at what distance a block
 * as high as its treetops opens into blocks of the ground with their trees; and the larger blocks open at that
 * distance at least, so that those are there to be opened. Smaller ones open as near as they ever do.
 */
final class TreesOut {

    private static final double METRE = 100;
    /** No nearer than the first of the finer blocks are wanted, and no further than the largest blocks all open. */
    private static final double LEAST = 400;
    private static final double MOST = 3_000;
    private static final double USUAL = 1_500;

    private final Dial dial = new Dial("Trees shown as trees within, metres", LEAST, MOST, Double.parseDouble(System
            .getProperty("land.trees", Double.toString(USUAL)))).ofFineness();

    /** Its slider. */
    Dial dial() {
        return dial;
    }

    /** How near the eye is where {@code block} opens, on a land seen so, being {@code usual} for the ground alone. */
    double opens(final Sighted seen, final Block block, final double usual) {
        final double trees = dial.value() * METRE;
        return switch (seen.woods(block)) {
            case OPENING -> trees;
            case FAR -> Math.max(usual, trees);
            case NONE -> usual;
        };
    }
}
