package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Way;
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

    /** A corner, on the map. */
    public record Corner(double x, double z) implements Scalar {
    }

    public Cornered {
        corners = List.copyOf(corners);
        if (corners.size() < 3) {
            throw new IllegalArgumentException(name + " goes round three corners at least");
        }
    }

    /** The way that goes round the corners as they are listed, called so; and the way back. */
    public Trace way(final String called, final boolean back) {
        final List<Corner> round = edge(back ? corners.reversed() : corners);
        final int many = round.size();
        final double first = turned(round, 0);
        final List<Step> bends = new ArrayList<>();
        final List<Step> falls = new ArrayList<>();
        // it begins half way along the straight from the first corner to the second
        double straight = far(round.get(0), round.get(1)) / 2;
        for (int k = 1; k <= many; k++) {
            final double turn = turned(round, k % many);
            final Curve curve = curve(turn);
            final double before = straight - curve.taken();
            if (before < 0) {
                throw new IllegalArgumentException(name + " has no room for its curve at " + round.get(k % many));
            }
            final double bend = Math.signum(turn) / round(turn);
            bends.addAll(List.of(new Step(before, 0), new Step(curve.eased(), bend), new Step(curve.round(), bend),
                    new Step(curve.eased(), 0)));
            falls.addAll(List.of(new Step(before, camber), new Step(curve.eased(), Math.signum(turn) * banked), new
                    Step( curve.round(), Math.signum(turn) * banked), new Step(curve.eased(), camber)));
            straight = far(round.get(k % many), round.get((k + 1) % many)) - curve.taken();
        }
        bends.add(new Step(far(round.get(0), round.get(1)) / 2 - curve(first).taken(), 0));
        final Corner one = round.get(0);
        final Corner next = round.get(1);
        return new Trace(called, new End(new Pose((one.x() + next.x()) / 2, (one.z() + next.z()) / 2, up, heading(one,
                next)), new Grade(0), new Crossfall(camber), new Curvature(0), lanes), Side.RIGHT, bends, List.of(),
                falls);
    }

    /** A curve: how long it is eased, how long it is round, and how far from its corner it begins. */
    private record Curve(double eased, double round, double taken) {
    }

    private Curve curve(final double turn) {
        final double radius = round(turn);
        final double eased = new Spiral(new Curvature(0), new Curvature(1 / radius)).length(new Design(speed, lanes
                .width()));
        final double all = StrictMath.toRadians(Math.abs(turn));
        final double on = all * radius - eased;
        if (on < 0) {
            throw new IllegalArgumentException(name + " turns too little at a corner to be eased into it");
        }
        // gone round from nought, heading along the map, to the right
        End at = new End(new Pose(0, 0, 0, 0), new Grade(0), new Crossfall(0), new Curvature(0), lanes);
        for (final Step step : List.of(new Step(eased, 1 / radius), new Step(on, 1 / radius), new Step(eased, 0))) {
            at = new PlainSection("a curve", at, new Run(step.length(), new Curvature(step.to()), new Grade(0),
                    new Crossfall(0)), lanes).works().out(Way.MAIN);
        }
        return new Curve(eased, on, at.at().x() / StrictMath.sin(all));
    }

    /** How far round a way's left edge goes: the further out of the two goes the further round. */
    private double round(final double turn) {
        return radius - Math.signum(turn) * median / 2;
    }

    /** The corners of the left edge of a way that goes round {@code line}, keeping to the right of it. */
    private List<Corner> edge(final List<Corner> line) {
        final List<Corner> edge = new ArrayList<>();
        for (int k = 0; k < line.size(); k++) {
            final double in = StrictMath.toRadians(heading(line.get(Math.floorMod(k - 1, line.size())), line.get(k)));
            final double half = StrictMath.toRadians(turned(line, k)) / 2;
            final double off = median / 2 / StrictMath.cos(half);
            edge.add(new Corner(line.get(k).x() + off * StrictMath.cos(in + half), line.get(k).z() - off
                    * StrictMath.sin(in + half)));
        }
        return edge;
    }

    /** How far the line turns at a corner, to the right, in degrees. */
    private double turned(final List<Corner> line, final int k) {
        final Corner at = line.get(k);
        return Math.IEEEremainder(heading(at, line.get((k + 1) % line.size())) - heading(line.get(Math.floorMod(k - 1,
                line.size())), at), 360);
    }

    private double heading(final Corner one, final Corner other) {
        return StrictMath.toDegrees(StrictMath.atan2(other.x() - one.x(), other.z() - one.z()));
    }

    private double far(final Corner one, final Corner other) {
        return StrictMath.hypot(other.x() - one.x(), other.z() - one.z());
    }
}
