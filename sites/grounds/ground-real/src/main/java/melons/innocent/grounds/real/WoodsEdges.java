package melons.innocent.grounds.real;

import java.util.Arrays;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * The step a place's measured heights take at the edges of its woods, which is how much of its trees is in them. It is
 * not the same everywhere: the satellite saw the crowns of a close wood in leaf and looked through a thin one, or a
 * plantation. So each place is asked for its own. From the open ground before an edge and from the wood behind it the
 * land is carried on, as it lies there, to the edge between them; what is left between the two is the step. It is had
 * from gentle land alone, where the lie of it hides none, and the middle one of all of them counts.
 *
 * <p>Held against South Tyrol's own survey of the ground round Pragser Wildsee: by that 0.30 to 0.35 of the trees'
 * height is in the measured heights there, and by this 0.29.
 *
 * @param measured the heights, in metres
 * @param trees    how high the trees are about each of them, in metres
 * @param wide     how many there are to a row
 * @param apart    how far apart they are, in metres
 */
record WoodsEdges(float[] measured, float[] trees, int wide, double apart) {

    /** How many points before an edge must be open, how many from it on are looked at, and the first in the wood. */
    private static final int OPEN = 5;
    private static final int WOODED = 7;
    private static final int WITHIN = 3;
    /** How high trees are in the open at most, and in a wood at least, in metres. */
    private static final double NONE = 0.5;
    private static final double TALL = 8;
    /** How steep the land may be across an edge, upward for each metre along: four degrees. */
    private static final double GENTLE = 0.07;
    /** How many edges it takes to say anything. */
    private static final int ENOUGH = 300;

    /** What share of the trees' height is in the heights on gentle land; nothing, where it has too few edges. */
    OptionalDouble share() {
        final double[] all = IntStream.range(0, measured.length).parallel().mapToObj(this::from).flatMapToDouble(
                shares -> shares).toArray();
        if (all.length < ENOUGH) {
            return OptionalDouble.empty();
        }
        Arrays.sort(all);
        return OptionalDouble.of(all[all.length / 2]);
    }

    /** The shares by the edges at one point, over which a wood may begin in any of four directions. */
    private DoubleStream from(final int point) {
        final int column = point % wide;
        final int row = point / wide;
        final int deep = measured.length / wide;
        if (column < WOODED || row < WOODED || column >= wide - WOODED || row >= deep - WOODED) {
            return DoubleStream.empty();
        }
        return IntStream.of(1, -1, wide, -wide).filter(way -> edge(point, way) && Math.abs(measured[point + WOODED
                * way] - measured[point - OPEN * way]) < GENTLE * apart * (OPEN + WOODED)).mapToDouble(way -> share(
                        point, way));
    }

    /** Whether all is open before a point and all is wood soon after it, going one way. */
    private boolean edge(final int point, final int way) {
        for (int at = 1; at <= OPEN; at++) {
            if (trees[point - at * way] >= NONE) {
                return false;
            }
        }
        for (int at = WITHIN - 1; at <= WOODED; at++) {
            if (trees[point + at * way] < TALL) {
                return false;
            }
        }
        return true;
    }

    /** The step at the edge, half a point on, as a share of how high the trees behind it are on the mean. */
    private double share(final int point, final int way) {
        double tall = 0;
        for (int at = WITHIN; at <= WOODED; at++) {
            tall += trees[point + at * way] / (WOODED - WITHIN + 1);
        }
        return (carried(point, way, WITHIN, WOODED) - carried(point, way, -OPEN, 1 - WITHIN)) / tall;
    }

    /** How high the land from one point to another beside an edge would be at it, going on as it lies between them. */
    private double carried(final int point, final int way, final int from, final int to) {
        double sum = 0;
        for (int at = from; at <= to; at++) {
            sum += measured[point + at * way];
        }
        final double rises = (measured[point + to * way] - measured[point + from * way]) / (double) (to - from);
        return sum / (to - from + 1) + rises * (0.5 - (from + to) / 2.0);
    }
}
