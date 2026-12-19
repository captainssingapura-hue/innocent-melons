package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.End;
import melons.innocent.road.sections.making.Step;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Side;

import java.util.List;

/**
 * Where the road turns back at its east end: the eastbound carriageway goes half round to the left and is the
 * westbound. It rises a little all the way, for water to run off where it is level across.
 *
 * @param x     where the middle of it is, east of the map's, in metres
 * @param z     and north
 * @param way   which way the road comes to it, in degrees from north
 * @param up    how high it is where the eastbound comes to it, over the sea
 * @param round how far round the middle of the road goes
 */
public record Turn(double x, double z, double way, double up, double round) implements Landing {

    private static final double DRAINED = 0.5;
    private static final double PERCENT = 100;
    private static final double METRE = 100;
    private static final double BACK = 180;
    private static final double BANKED = 3;

    private Ring ring() {
        return new Ring(x, z, round);
    }

    /** How long it is, from the one carriageway to the other, along its left edge. */
    private double length() {
        return StrictMath.PI * ring().edge() + ring().eased();
    }

    @Override
    public End westward(final boolean westbound) {
        return ring().end(westbound ? way + BACK : way, westbound ? 1 : -1, west(westbound), DRAINED);
    }

    @Override
    public double west(final boolean westbound) {
        return westbound ? up + length() / METRE * DRAINED / PERCENT : up;
    }

    @Override
    public double rises(final boolean westbound) {
        return (westbound ? -DRAINED : DRAINED) / PERCENT;
    }

    /** It, from the eastbound carriageway to the westbound, called {@code name}. */
    public Trace turned(final String name) {
        final double bend = -1 / ring().edge();
        final double eased = ring().eased();
        final double half = (StrictMath.PI * ring().edge() - eased) / 2;
        return new Trace(name, westward(false), Side.RIGHT, List.of(new Step(eased, bend), new Step(half, bend),
                new Step(half, bend), new Step(eased, 0)), List.of(new Step(length(), DRAINED)), List.of(new Step(eased,
                        0), new Step(half, -BANKED), new Step(half, 0), new Step(eased, Ramp.CAMBER)));
    }
}
