package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * Proposes a bridge for something over a land, to be written down: spans as long as each other and none too long, each
 * pier as far down as it needs to go to stand in the land, and the land dug away from its deck just as far out as it
 * has to be. It is a proposal; the specification is what is written, and nobody asks this again.
 *
 * @param name     what the bridge is to be called
 * @param supports what it is to support
 * @param under    the underside of each of those, in centimetres and over the sea
 * @param land     the land as it lies
 * @param datum    how high over the sea the land's height of nothing is, in centimetres
 */
public record ProposedBridge(String name, List<Part> supports, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** Its deck: how thick its slab is, and its girder, for spans no longer than this. In metres. */
    private static final double SLAB = 0.3;
    private static final Bridge.Girder GIRDER = new Bridge.Girder(3, 1.5);
    private static final double SPAN = 30;
    /** A pier, how thick; and how far into the land it goes. */
    private static final double THICK = 1.5;
    private static final double INTO = 3;
    /** How steep the land is dug away, how far past it that goes, in centimetres, and the furthest. */
    private static final double STEEP = 1;
    private static final double PAST = 30;
    private static final double STEP = 0.5;
    private static final double FURTHEST = 40;

    public Bridge found() {
        final Bridge bare = bridge(List.of(), STEP);
        final Strip bed = new Bed(bare, under).strip();
        final double length = bed.along().getLast() / METRE;
        final int spans = (int) Math.max(1, Math.ceil(length / SPAN));
        final List<Bridge.Pier> piers = new ArrayList<>();
        for (int k = 1; k < spans; k++) {
            final Bridge.Pier some = new Bridge.Pier(Math.rint(length * k / spans * 10) / 10, GIRDER.wide(), THICK,
                    bare.deep() + 1);
            piers.add(new Bridge.Pier(some.along(), some.wide(), some.thick(), Math.ceil((down(new Built(bare, bed)
                    .pier(some), bed, some) + INTO) / STEP) * STEP));
        }
        for (double out = STEP; out <= FURTHEST; out += STEP) {
            final Bridge one = bridge(piers, out);
            if (new Rim(land, datum).clear(new Built(one, bed).cleared(), 1) >= PAST) {
                return one;
            }
        }
        throw new IllegalStateException("the land beside " + name + " cannot be dug away within " + FURTHEST + " m");
    }

    private Bridge bridge(final List<Bridge.Pier> piers, final double out) {
        return new Bridge(name, supports, SLAB, GIRDER, piers, new Sides.Side(STEEP, out));
    }

    /** How far under the bridge's surface the lowest of the land under a pier is, in metres. */
    private double down(final Cast pier, final Strip bed, final Bridge.Pier said) {
        final double up = bed.leftAt(said.along() * METRE).plus(bed.rightAt(said.along() * METRE)).times(0.5).up();
        double lowest = Double.POSITIVE_INFINITY;
        for (final Spot corner : pier.top().corners()) {
            lowest = Math.min(lowest, land.made(corner.across(), corner.along()) + datum);
        }
        return (up - lowest) / METRE;
    }
}
