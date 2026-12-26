package melons.innocent.grounds.roads;

import melons.innocent.core.faces.Patch;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.under.Sheets;

import java.util.List;

/**
 * Beyond an edge of a pavement: told by how far out, and how high over the edge.
 *
 * @param top    the pavement's top
 * @param right  whether it is beyond the right edge
 * @param beyond how far beyond that it is counted from, in centimetres
 */
record Beside(Strip top, boolean right, double beyond) {

    /** The ground from so far out to so far. */
    Strip strip(final double from, final double to) {
        return right ? top.rightward(beyond + from, beyond + to) : top.leftward(beyond + from, beyond + to);
    }

    /** A line along it, so far out and so high, told where the pavement is. */
    List<Spot> line(final double out, final double high) {
        final Strip strip = strip(out, out + 1).raised(high);
        return right ? strip.left() : strip.right();
    }

    /**
     * A line across it drawn all along it, each corner so far out and so high: facing the road where {@code way} is
     * less than nothing, and else away.
     */
    void drawn(final double[][] across, final int way, final List<Patch> patches) {
        for (int k = 0; k + 1 < across.length; k++) {
            final List<Spot> low = line(across[k][0], across[k][1]);
            final List<Spot> high = line(across[k + 1][0], across[k + 1][1]);
            final List<Spot> behind = line(across[k][0] - way * 100, across[k][1]);
            for (int at = 0; at + 1 < low.size(); at++) {
                final List<Spot> corners = List.of(low.get(at), low.get(at + 1), high.get(at + 1), high.get(at));
                patches.addAll(new Sheets().patches(corners, new Sheets().away(corners, behind.get(at))));
            }
        }
    }
}
