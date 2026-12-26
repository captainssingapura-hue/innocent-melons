package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Step;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * A road round, through corners: straight from each toward the next, and round each in a curve eased into and out of
 * as its speed asks, and banked. It has two ways, side by side, each with corners of its own as far from the other's as
 * the two are apart; and each comes back to where it began. Part of making a specification.
 *
 * @param name    what it is called
 * @param corners the corners of the line between its two ways, going round, in centimetres
 * @param radius  how far round each is, in centimetres
 * @param lanes   what lies across each way
 * @param median  how far apart the two ways are
 * @param up      how high it is
 * @param speed   how fast it is made for, in km/h
 * @param camber  how it falls across on a straight, to the right, in percent
 * @param banked  and in a curve, into it
 */
public record Cornered(String name, List<Corner> corners, double radius, Lanes lanes, double median, double up,
                       double speed, double camber, double banked) implements Scalar {

    public Cornered {
        corners = List.copyOf(corners);
        if (corners.size() < 3) {
            throw new IllegalArgumentException(name + " goes round three corners at least");
        }
    }

    /** The way that goes round the corners as they are listed, called so; and the way back. */
    public Trace way(final String called, final boolean back) {
        final Line middle = new Line(corners, true);
        final Line round = (back ? middle.back() : middle).beside(median / 2);
        final int many = corners.size();
        final List<Step> bends = new ArrayList<>();
        final List<Step> falls = new ArrayList<>();
        // it begins half way along the straight from the first corner to the second
        double straight = round.far(0) / 2;
        for (int k = 1; k <= many; k++) {
            final Turning.Curve curve = curve(round.turned(k % many));
            final double sign = Math.signum(round.turned(k % many));
            final double before = straight - curve.taken();
            if (before < 0) {
                throw new IllegalArgumentException(name + " has no room for its curve at " + round.place(k));
            }
            final double bend = sign / curve.radius();
            bends.addAll(List.of(new Step(before, 0), new Step(curve.eased(), bend), new Step(curve.round(), bend),
                    new Step(curve.eased(), 0)));
            falls.addAll(List.of(new Step(before, camber), new Step(curve.eased(), sign * banked), new Step(curve
                    .round(), sign * banked), new Step(curve.eased(), camber)));
            straight = round.far(k) - curve.taken();
        }
        bends.add(new Step(round.far(0) / 2 - curve(round.turned(0)).taken(), 0));
        final Corner one = round.place(0);
        final Corner next = round.place(1);
        return new Trace(called, new End(new Pose((one.x() + next.x()) / 2, (one.z() + next.z()) / 2, up, round
                .heading(0)), new Grade(0), new Crossfall(camber), new Curvature(0), lanes), Side.RIGHT, bends,
                List.of(), falls);
    }

    /** The curve of a way's left edge: the further out of the two goes the further round. */
    private Turning.Curve curve(final double turn) {
        return new Turning(speed, lanes).curve(radius - Math.signum(turn) * median / 2, turn);
    }
}
