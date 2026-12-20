package melons.innocent.grounds.works.under;

import java.util.Arrays;
import java.util.List;

/**
 * The sides of an earthwork as they are tried, at each of some places along either edge: further out bit by bit, and
 * steeper where one that steep has not met the land by so far out. The steepest is as good as a wall. In metres.
 */
final class Tried {

    private static final double STEP = 0.5;

    /** How steep a side may be, and how far out it is tried so. */
    record Lean(double steep, double furthest) {
    }

    private final List<Lean> leans;
    private final double[][] out;
    private final int[][] lean;

    Tried(final List<Lean> leans, final int places) {
        this.leans = leans;
        this.out = new double[2][places];
        this.lean = new int[2][places];
        for (final double[] side : out) {
            Arrays.fill(side, STEP);
        }
    }

    /** How it is at a place of an edge: the left one is nothing, and the right one. */
    Sides.Side at(final int side, final int place) {
        return new Sides.Side(leans.get(lean[side][place]).steep(), out[side][place]);
    }

    /** Those that are marked are to be steeper: begun again so, as far out as any begins. */
    void steeper(final boolean[][] which) {
        for (int side = 0; side < 2; side++) {
            for (int place = 0; place < which[side].length; place++) {
                if (which[side][place]) {
                    steeper(side, place);
                }
            }
        }
    }

    private void steeper(final int side, final int place) {
        lean[side][place]++;
        out[side][place] = STEP;
        if (lean[side][place] == leans.size()) {
            throw new IllegalStateException("however steep, no side meets the land");
        }
    }

    /** Goes on with those that are marked; whether there are any. Nothing is left to try where this is refused. */
    boolean further(final boolean[][] more) {
        boolean any = false;
        for (int side = 0; side < 2; side++) {
            for (int place = 0; place < more[side].length; place++) {
                if (!more[side][place]) {
                    continue;
                }
                any = true;
                out[side][place] += STEP;
                if (out[side][place] > leans.get(lean[side][place]).furthest()) {
                    steeper(side, place);
                }
            }
        }
        return any;
    }
}
