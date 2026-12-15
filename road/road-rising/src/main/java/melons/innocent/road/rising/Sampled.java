package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.VerticalCurve;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Rules;

/**
 * A road looked at at places evenly along it: where its middle is at each, and how far it reaches either side. Each
 * place has a number of its own among all the roads'.
 *
 * @param line  its line
 * @param first the number of its first place
 * @param count how many places there are
 * @param crest how sharply it may bend over a crest for what is beyond to be seen in time: a radius, in metres
 * @param speed how fast it is driven, in km/h
 * @param steep how steeply it may rise or fall, at most, a share of how far it goes
 */
record Sampled(Alignment line, int first, int count, double crest, double speed, double steep)
        implements Scalar {

    /** How far apart the places are, at most, in centimetres. */
    static final double APART = 1_000;
    private static final double METRE = 100;
    private static final double PERCENT = 100;

    /** {@code line}, of a road built by {@code rules}, its first place numbered {@code first}. */
    Sampled(final Alignment line, final Rules rules, final int first) {
        this(line, first, (int) Math.max(2, Math.ceil(line.road().length() / APART)) + 1,
                // so many metres for each percent its slope changes: a hundred times that is the radius
                new VerticalCurve(new Grade(0), new Grade(PERCENT)).crest(new Design(rules.motion().speed(),
                        APART)) / METRE, rules.motion().speed(), rules.falls().steepest() / PERCENT);
    }

    String name() {
        return line.road().road().name();
    }

    double length() {
        return line.road().length();
    }

    /** How far apart the places are. */
    double apart() {
        return length() / (count - 1);
    }

    /** How far along place {@code k} is. */
    double at(final int k) {
        return Math.min(length(), k * apart());
    }

    /** The middle of its carriageway {@code s} along, across and along the map; and half as wide as it is. */
    double[] middle(final double s) {
        final Pose at = line.at(s);
        final double left = line.road().edge(Side.LEFT, s);
        final double right = line.road().edge(Side.RIGHT, s);
        final double heading = Math.toRadians(at.heading());
        final double across = (right - left) / 2;
        return new double[] {at.x() + across * StrictMath.cos(heading), at.z() - across * StrictMath.sin(heading),
            (left + right) / 2};
    }
}
