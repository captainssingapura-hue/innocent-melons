package melons.innocent.demos.minimap;

import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.sections.Step;
import melons.innocent.road.spec.Side;

import java.util.List;

/**
 * Where a road for both ways turns back: the lane going out of it swings a little to its right, goes round to the left
 * in one bend, and comes back into the lane going the other way, level all through. It is told along its inner edge,
 * which leaves the road's middle line and comes back to the very same place, so it is the same on either side of that
 * line and only how far it swings out first is to be found.
 *
 * @param name what it is called
 * @param from the end of the lane it goes on from
 */
record Loop(String name, End from) {

    /** How far round its inner edge goes where it swings out, and where it goes round, in centimetres. */
    private static final double OUT = 1_600;
    private static final double ROUND = 900;
    /** How fast it is made for, in km/h, and how much longer it is eased than that asks. */
    private static final double SPEED = 12;
    private static final double EASY = 1.02;
    private static final double MOST = 4_000;
    private static final int HALVED = 60;

    /** The loop itself. */
    Trace trace() {
        double low = 0;
        double high = MOST;
        for (int k = 0; k < HALVED; k++) {
            final double middle = (low + high) / 2;
            // swung out too little it comes back beyond the line, and too much, short of it
            final boolean little = aside(middle) < 0;
            low = little ? middle : low;
            high = little ? high : middle;
        }
        return swung((low + high) / 2);
    }

    /** How far to the right of the line it began on it comes back, swung out over so far. */
    private double aside(final double swing) {
        final End back = swung(swing).whole().works().out(Way.MAIN);
        final double way = StrictMath.toRadians(from.at().heading());
        return (back.at().x() - from.at().x()) * StrictMath.cos(way) - (back.at().z() - from.at().z()) * StrictMath.sin(
                way);
    }

    private Trace swung(final double swing) {
        final double easedOut = eased(OUT);
        final double easedRound = eased(ROUND);
        final double turned = (easedOut + swing) / OUT;
        final double round = (StrictMath.PI + 2 * turned) * ROUND - easedRound;
        final List<Step> bends = List.of(new Step(easedOut, 1 / OUT), new Step(swing, 1 / OUT), new Step(easedOut, 0),
                new Step(easedRound, -1 / ROUND), new Step(round, -1 / ROUND), new Step(easedRound, 0),
                new Step(easedOut, 1 / OUT), new Step(swing, 1 / OUT), new Step(easedOut, 0));
        return new Trace(name, from, Side.RIGHT, bends, List.of(), List.of());
    }

    private double eased(final double radius) {
        return EASY * new Spiral(new Curvature(0), new Curvature(1 / radius)).length(new Design(SPEED, from.lanes()
                .width()));
    }
}
