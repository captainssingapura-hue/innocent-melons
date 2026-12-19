package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.making.Step;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * A tower the road winds round, up or down, both its carriageways turning left round one middle on the crest, each on a
 * ring of its own. So each comes and goes on its own side of the crest and neither crosses the other. Whole turns: a
 * carriageway goes on along the very line it came by. Heights and places are in metres, as the map has them.
 *
 * @param x      where its middle is, east of the map's
 * @param z      and north
 * @param way    which way the crest goes there, eastward, in degrees from north
 * @param west   how high the road is where it comes to it from the west, over the sea
 * @param east   and from the east
 * @param turns  how many times round it goes
 * @param inner  how far round the middle of the eastbound carriageway goes
 * @param outer  and of the westbound
 */
public record Ramp(double x, double z, double way, double west, double east, int turns, double inner, double outer)
        implements Landing {

    /** What lies across either carriageway: one lane, its wide shoulder on the right. */
    public static final Lanes LANES = new Lanes(75, List.of(350.0), 250);
    static final double CAMBER = 2.5;
    private static final double METRE = 100;
    private static final double PERCENT = 100;
    private static final double BACK = 180;
    private static final double BANKED = 3;

    private Ring ring(final boolean westbound) {
        return new Ring(x, z, westbound ? outer : inner);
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
        return west;
    }

    @Override
    public End westward(final boolean westbound) {
        return ring(westbound).end(heading(westbound), westbound ? 1 : -1, west, slope(westbound));
    }

    /** Where a carriageway leaves it eastward, or comes to it from the east. */
    public End eastward(final boolean westbound) {
        return ring(westbound).end(heading(westbound), westbound ? -1 : 1, east, slope(westbound));
    }

    private double heading(final boolean westbound) {
        return westbound ? way + BACK : way;
    }

    /**
     * A carriageway round and round it, called {@code name}: eased into its ring, as many times round as it goes, and
     * eased out along the line it came by. It comes off its camber as it is eased in, and is turned into the ring over
     * a quarter round after that. It is told half a turn at a time, so that no piece of it lies over itself.
     */
    public Trace wound(final String name, final boolean westbound) {
        final double bend = -1 / ring(westbound).edge();
        final double eased = ring(westbound).eased();
        final double half = (2 * StrictMath.PI * ring(westbound).edge() * turns - eased) / (2 * turns);
        final List<Step> bends = new ArrayList<>(List.of(new Step(eased, bend)));
        for (int k = 0; k < 2 * turns; k++) {
            bends.add(new Step(half, bend));
        }
        bends.add(new Step(eased, 0));
        final double round = half * 2 * turns;
        final List<Step> falls = List.of(new Step(eased, 0), new Step(half / 2, -BANKED), new Step(round - half,
                -BANKED), new Step(half / 2, 0), new Step(eased, CAMBER));
        final End from = westbound ? eastward(true) : westward(false);
        return new Trace(name, from, Side.RIGHT, bends, List.of(new Step(round + 2 * eased, slope(westbound))), falls);
    }
}
