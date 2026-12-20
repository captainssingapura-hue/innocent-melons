package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a bridge, what it supports and the land fit, each as it is stated and none knowing the others: each pier
 * stands in the land, all its foot; none of its spans is longer than is done; and where the land is dug away from its
 * deck, that has come out of the land where it ends, all round.
 *
 * @param bridge the bridge
 * @param under  the underside of each thing it supports, in centimetres and over the sea
 * @param land   the land as it lies
 * @param datum  how high over the sea the land's height of nothing is, in centimetres
 */
public record FittedBridge(Bridge bridge, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** How far into the land a pier goes at the least, and the longest a span may be, in metres. */
    private static final double INTO = 1;
    private static final double SPAN = 40;

    /** What is wrong, in words; nothing, where all fits. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final Strip bed = new Bed(bridge, under).strip();
        final Built built = new Built(bridge, bed);
        double before = 0;
        for (final Bridge.Pier pier : bridge.piers()) {
            span(before, pier.along(), problems);
            before = pier.along();
            final Cast stands = built.pier(pier);
            double into = Double.POSITIVE_INFINITY;
            for (final Spot corner : stands.top().corners()) {
                into = Math.min(into, land.made(corner.across(), corner.along()) + datum - corner.up() + stands
                        .thick());
            }
            if (into < INTO * METRE) {
                problems.add(String.format("its pier at %.0f m is %.1f m into the land", pier.along(), into / METRE));
            }
        }
        span(before, bed.along().getLast() / METRE, problems);
        final double clear = new Rim(land, datum).clear(built.cleared(), 1);
        if (clear < 0) {
            problems.add(String.format("where the land is dug away from it that ends %.0f cm under the land", -clear));
        }
        return problems;
    }

    private void span(final double from, final double to, final List<String> problems) {
        if (to <= from) {
            problems.add(String.format("a pier at %.0f m, past its end", from));
        } else if (to - from > SPAN) {
            problems.add(String.format("its span from %.0f to %.0f m is %.0f m long", from, to, to - from));
        }
    }
}
