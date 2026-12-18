package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a road is drawn: straight from corner to corner, and round each in a curve.
 *
 * @param corners where it goes, from its first to its last, across the map and along it, in metres
 * @param round   how far round its middle goes at each corner between, in metres
 */
record Course(List<Sweep.Spot> corners, double round) implements Scalar {

    private static final double METRE = 100;
    /** How many steps a bend is gone round in, to find where it comes out. */
    private static final int STEPS = 2_000;

    Course {
        corners = List.copyOf(corners);
    }

    /**
     * Its sections, for a road whose line is {@code right} to the right of where it is drawn, beginning {@code first}
     * on from its first corner and ending {@code last} short of its last, each laid so. Each change of bend is eased
     * as long as {@code eases} says, in order, into each corner and out of it; or not at all, if it says nothing. Each
     * straight is as long as keeps the road on the lines between its corners, however its bends are eased.
     */
    List<Section> sections(final double right, final double first, final double last, final List<Laid> laid,
                           final List<Double> eases) {
        final List<Section> sections = new ArrayList<>();
        double cut = first;
        int bends = 0;
        for (int k = 1; k < corners.size(); k++) {
            final Sweep.Spot from = corners.get(k - 1);
            final Sweep.Spot to = corners.get(k);
            final double straight = METRE * StrictMath.hypot(to.x() - from.x(), to.z() - from.z());
            final double turn = k == corners.size() - 1 ? 0 : Math.IEEEremainder(heading(to, corners.get(k + 1))
                    - heading(from, to), 360);
            // what keeps to the right of the middle goes round less to the right, and more to the left
            final double radius = round * METRE - Math.signum(turn) * right;
            final boolean eased = eases.size() > 2 * bends + 1;
            final double[] taken = turn == 0 ? new double[] {0, 0} : taken(radius, Math.toRadians(Math.abs(turn)),
                    eased ? eases.get(2 * bends) : 0, eased ? eases.get(2 * bends + 1) : 0);
            final double left = straight - cut - (k == corners.size() - 1 ? last : taken[0]);
            if (left < 0) {
                throw new IllegalArgumentException("no room to go straight from " + from + " to " + to + ": " + left);
            }
            sections.add(new Section(left, laid));
            if (turn != 0) {
                sections.add(curve(radius, turn, laid));
                bends++;
            }
            cut = taken[1];
        }
        return sections;
    }

    /**
     * How far from where the lines through a corner meet a road's bend round it begins, and how far on from there it
     * ends, as far as its straights are concerned: its line going round {@code radius}, so far round as {@code turn},
     * in radians, eased into it as long as {@code in} says and out of it as long as {@code out}, each change half
     * before where the bend is said to change and half after. Where they are drawn, its corners' lines are as far from
     * its own as its middle is from its line.
     */
    private double[] taken(final double radius, final double turn, final double in, final double out) {
        final double aside = (round * METRE - radius) * StrictMath.tan(turn / 2);
        final double arc = radius * turn;
        if (in + out == 0 || arc < (in + out) / 2) {
            return new double[] {round * METRE * StrictMath.tan(turn / 2), round * METRE * StrictMath.tan(turn / 2)};
        }
        // from where it begins to ease into the bend to where it is out of it, as its line goes, by Simpson's rule
        final double length = arc + (in + out) / 2;
        final double step = length / STEPS;
        double x = 0;
        double z = 0;
        for (int k = 0; k <= STEPS; k++) {
            final double weight = k == 0 || k == STEPS ? 1 : k % 2 == 1 ? 4 : 2;
            final double heading = turned(k * step - in / 2, radius, arc, in, out);
            x += weight * StrictMath.cos(heading);
            z += weight * StrictMath.sin(heading);
        }
        x *= step / 3;
        z *= step / 3;
        final double before = x - z * StrictMath.cos(turn) / StrictMath.sin(turn);
        final double after = z / StrictMath.sin(turn);
        return new double[] {aside + before - in / 2, aside + after - out / 2};
    }

    /** How far round a bend so eased has turned, {@code s} on from where it is said to begin. */
    private double turned(final double s, final double radius, final double arc, final double in, final double out) {
        if (s < in / 2) {
            final double into = s + in / 2;
            return into * into / (2 * in * radius);
        }
        if (s < arc - out / 2) {
            return s / radius;
        }
        final double outOf = s - (arc - out / 2);
        return (arc - out / 2 + outOf - outOf * outOf / (2 * out)) / radius;
    }

    /** How far out of its junction's middle {@code mouth} is, the way it faces. */
    double out(final Mouth mouth) {
        final double way = Math.toRadians(mouth.facing());
        return mouth.x() * StrictMath.sin(way) + mouth.z() * StrictMath.cos(way);
    }

    Section curve(final double radius, final double turn, final List<Laid> laid) {
        return new Section(radius * Math.toRadians(Math.abs(turn)), laid).bending(new Bend.Curve(radius, turn > 0
                ? Side.RIGHT : Side.LEFT));
    }

    private double heading(final Sweep.Spot from, final Sweep.Spot to) {
        return Math.toDegrees(StrictMath.atan2(to.x() - from.x(), to.z() - from.z()));
    }
}
