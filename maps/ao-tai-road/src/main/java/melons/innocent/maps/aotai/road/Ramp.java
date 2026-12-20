package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Side;

import java.util.List;
import java.util.Optional;

/**
 * A tower the road winds round, up or down, turning left round one middle. Either both its carriageways do, each on a
 * ring of its own, so that each comes and goes on its own side of the crest and neither crosses the other; or the two
 * come together before it and go round as one road for both ways, and part again after it. Whole turns: it goes on
 * along the very line it came by. Heights and places are in metres, as the map has them.
 *
 * @param x      where its middle is, east of the map's
 * @param z      and north
 * @param way    which way the crest goes there, eastward, in degrees from north
 * @param west   how high the road is where it comes to it from the west, over the sea: along its left edge
 * @param east   and from the east
 * @param turns  how many times round it goes
 * @param inner  how far round the middle of the eastbound carriageway goes; or of the road, where the two are one
 * @param outer  and of the westbound, on a ring of its own; none, where they are one
 */
public record Ramp(double x, double z, double way, double west, double east, int turns, double inner,
                   Optional<Double> outer) implements Landing {

    static final double CAMBER = 2.5;
    private static final double METRE = 100;
    private static final double PERCENT = 100;
    private static final double BACK = 180;
    private static final double BANKED = 3;

    /** With a ring for either carriageway. */
    public Ramp(final double x, final double z, final double way, final double west, final double east, final int turns,
                final double inner, final double outer) {
        this(x, z, way, west, east, turns, inner, Optional.of(outer));
    }

    /** Whether both carriageways go round it as one road. */
    public boolean together() {
        return outer.isEmpty();
    }

    private Ring ring(final boolean westbound) {
        return together() ? new Ring(x, z, inner, new RidgeStandard().bothWays()) : new Ring(x, z, westbound ? outer
                .orElseThrow() : inner);
    }

    /** How steeply a carriageway rises on it the way it goes, along its left edge, in percent. */
    public double slope(final boolean westbound) {
        final double length = 2 * StrictMath.PI * ring(westbound).edge() * turns + ring(westbound).eased();
        return (westbound ? west - east : east - west) * METRE / length * PERCENT;
    }

    @Override
    public double rises(final boolean westbound) {
        return (westbound ? -1 : 1) * slope(westbound) / PERCENT;
    }

    @Override
    public double west(final boolean westbound) {
        return together() ? westward(westbound).at().up() / METRE : west;
    }

    /** How high a carriageway is where it leaves it eastward, or comes to it from the east. */
    public double east(final boolean westbound) {
        return together() ? eastward(westbound).at().up() / METRE : east;
    }

    @Override
    public End westward(final boolean westbound) {
        return together() ? beside(whole(false), westbound) : ring(westbound).end(heading(westbound), westbound ? 1
                : -1, west, slope(westbound));
    }

    /** Where a carriageway leaves it eastward, or comes to it from the east. */
    public End eastward(final boolean westbound) {
        return together() ? beside(whole(true), westbound) : ring(westbound).end(heading(westbound), westbound ? -1 : 1,
                east, slope(westbound));
    }

    /** Where the one road for both ways begins, or where it ends, told eastward. */
    private End whole(final boolean ends) {
        return ring(false).end(way, ends ? 1 : -1, ends ? east : west, slope(false));
    }

    /** Where a carriageway goes on from that road, or comes to it: the two lie in one plane with it. */
    private End beside(final End whole, final boolean westbound) {
        final Lanes lanes = new RidgeStandard().lanes();
        if (westbound) {
            return new End(whole.at(), whole.slope(), whole.fall(), whole.bend(), lanes.reversed()).reversed();
        }
        return new End(whole.across(lanes.width() + new RidgeStandard().apart()), whole.slope(), whole.fall(), whole
                .bend(), lanes);
    }

    private double heading(final boolean westbound) {
        return westbound ? way + BACK : way;
    }

    /**
     * A carriageway round and round it, or the one road for both ways, called {@code name}: eased into its ring, as
     * many times round as it goes, and eased out along the line it came by. It comes off its camber as it is eased in,
     * and is turned into the ring over a quarter round after that. So it is one spiral, as steep and as tight all the
     * way, between its two ends.
     */
    public Trace wound(final String name, final boolean westbound) {
        if (together() && westbound) {
            throw new IllegalArgumentException("both ways go round it as one road, which is told eastward");
        }
        final double bend = -1 / ring(westbound).edge();
        final double eased = ring(westbound).eased();
        final double round = 2 * StrictMath.PI * ring(westbound).edge() * turns - eased;
        final double half = round / (2 * turns);
        final List<Step> bends = List.of(new Step(eased, bend), new Step(round, bend), new Step(eased, 0));
        final List<Step> falls = List.of(new Step(eased, 0), new Step(half / 2, -BANKED), new Step(round - half,
                -BANKED), new Step(half / 2, 0), new Step(eased, CAMBER));
        final End from = together() ? whole(false) : westbound ? eastward(true) : westward(false);
        return new Trace(name, from, Side.RIGHT, bends, List.of(new Step(round + 2 * eased, slope(westbound))), falls);
    }
}
