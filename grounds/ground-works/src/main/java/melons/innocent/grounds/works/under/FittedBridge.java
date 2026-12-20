package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a bridge, what it supports and the land fit, each as it is stated and none knowing the others: each pier
 * stands in the land, all its foot, and is not too thin for how high it is; none of its spans is longer than is done
 * with a girder as deep; neither of its ends is high over the land with no pier; and where the land is dug away from
 * its deck, that has come out of the land where it ends, all round.
 *
 * @param bridge the bridge
 * @param under  the underside of each thing it supports, in centimetres and over the sea
 * @param land   the land as it lies
 * @param datum  how high over the sea the land's height of nothing is, in centimetres
 */
public record FittedBridge(Bridge bridge, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** How far into the land a pier goes at the least, in metres; and how many times as high as thick it may be. */
    private static final double INTO = 1;
    private static final double SLENDER = 35;
    /** The longest a span may be, in metres, and how many times as long as its girder is deep at the deeper end. */
    private static final double SPAN = 150;
    private static final double DEEP = 25;

    /** What is wrong, in words; nothing, where all fits. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final Strip bed = new Bed(bridge, under).strip();
        final Built built = new Built(bridge, bed);
        final double length = bed.along().getLast() / METRE;
        double before = 0;
        for (final Bridge.Pier pier : bridge.piers()) {
            span(before, pier.along(), problems);
            before = pier.along();
            stands(pier, built.pier(pier), problems);
        }
        span(before, length, problems);
        for (final double end : new double[] {0, length}) {
            final double high = new Rim(land, datum).over(bed.leftAt(end * METRE).plus(bed.rightAt(end * METRE)).times(
                    0.5)) / METRE;
            if (high > Spans.HANGS && bridge.piers().stream().noneMatch(pier -> Math.abs(pier.along() - end) < pier
                    .thick())) {
                problems.add(String.format("its end at %.0f m is %.0f m over the land, with no pier", end, high));
            }
        }
        final double clear = new Rim(land, datum).clear(built.cleared(), 1);
        if (clear < 0) {
            problems.add(String.format("where the land is dug away from it that ends %.0f cm under the land", -clear));
        }
        return problems;
    }

    /** Its piers as they stand, over the sea: whoever knows what else is there can ask whether they are clear of it. */
    public List<Cast> piers() {
        final Built built = new Built(bridge, new Bed(bridge, under).strip());
        return bridge.piers().stream().map(built::pier).toList();
    }

    private void stands(final Bridge.Pier pier, final Cast stands, final List<String> problems) {
        double into = Double.POSITIVE_INFINITY;
        for (final Spot corner : stands.foot().corners()) {
            into = Math.min(into, land.made(corner.across(), corner.along()) + datum - corner.up());
        }
        if (into < INTO * METRE) {
            problems.add(String.format("its pier at %.0f m is %.1f m into the land", pier.along(), into / METRE));
        }
        // as thick as it is half way down
        final double thick = Math.min(pier.thick(), pier.wide()) + pier.spread() * pier.down();
        if (pier.down() > SLENDER * thick) {
            problems.add(String.format("its pier at %.0f m is %.0f m high and only %.1f m thick", pier.along(), pier
                    .down(), thick));
        }
    }

    private void span(final double from, final double to, final List<String> problems) {
        final double most = Math.min(SPAN, DEEP * Math.max(bridge.girder().deepAt(from), bridge.girder().deepAt(to)));
        if (to <= from) {
            problems.add(String.format("a pier at %.0f m, past its end", from));
        } else if (to - from > most) {
            problems.add(String.format("its span from %.0f to %.0f m is %.0f m long", from, to, to - from));
        }
    }
}
