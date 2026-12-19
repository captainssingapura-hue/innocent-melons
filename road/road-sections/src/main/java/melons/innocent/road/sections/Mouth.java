package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Pose;

/**
 * An end of a junction: where one road comes into it, or goes out.
 *
 * @param name   what it is called, its own at its junction
 * @param street the street it is of: the two ways of one come to a junction side by side, and nobody turns back from
 *               the one into the other unless that is stated
 * @param in     whether traffic comes in by it; or goes out
 * @param end    the end, told the way its traffic goes
 * @param corner how far round the edge of the ground goes from it to the next mouth with the clock, in centimetres;
 *               nothing, where there is no corner and it is one smooth line
 */
public record Mouth(String name, String street, boolean in, End end, double corner) implements Scalar {

    public Mouth {
        if (name == null || name.isBlank() || street == null || street.isBlank()) {
            throw new IllegalArgumentException("a mouth has a name, and is of a street: " + name + ", " + street);
        }
        if (!(corner >= 0) || !Double.isFinite(corner)) {
            throw new IllegalArgumentException("a corner goes some way round, not " + corner);
        }
    }

    /** The way out of the junction there. */
    Sweep.Way out() {
        final double way = StrictMath.toRadians(end.at().heading());
        final int sign = in ? -1 : 1;
        return new Sweep.Way(sign * StrictMath.sin(way), sign * StrictMath.cos(way));
    }

    /** And into it. */
    Sweep.Way inward() {
        return new Sweep.Way(-out().x(), -out().z());
    }

    /** Where its edges are, on the left and on the right as one goes out. */
    Sweep.Spot left() {
        return spot(in ? end.lanes().width() : 0);
    }

    Sweep.Spot right() {
        return spot(in ? 0 : end.lanes().width());
    }

    /** Where the middle of a lane is. */
    Sweep.Spot lane(final int lane) {
        return spot(end.lanes().middle(lane));
    }

    private Sweep.Spot spot(final double across) {
        final Pose at = end.across(across);
        return new Sweep.Spot(at.x(), at.z());
    }
}
