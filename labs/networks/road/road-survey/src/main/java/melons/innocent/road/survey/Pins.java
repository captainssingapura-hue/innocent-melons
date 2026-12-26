package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * Pins a road every so often to as far aside as it is wanted to be round about there, and the places between two pins
 * far enough from where it is not wanted elsewhere to where it is: going over as gently as how fast it is driven asks.
 *
 * @param speed how fast the road is driven, in km/h: the faster, the further apart
 */
record Pins(double speed) implements Scalar {

    /** How far apart along a road it is looked at; and how little aside does not matter. */
    private static final double LOOKED = 1_000;
    private static final double HAIR = 10;
    /** How far apart two pins are: so much for each square of a km/h, and no less. */
    private static final double APART = 2;
    private static final double LEAST = 5_000;
    /** The sharpest bend a road goes over by: so many centimetres' radius for each square of a km/h. */
    private static final double RADIUS = 50;

    /**
     * How long a road takes to go aside by so much, a bend one way and then the other, and come to so steep a slope.
     */
    double over(final double by, final double slope) {
        return Math.max(LEAST, Math.max(2 * Math.sqrt(Math.abs(by) * RADIUS) * speed, Math.abs(slope) * RADIUS * speed
                * speed / 2));
    }

    /** Those of a road so long, {@code aside} saying how far to the left it is wanted along it. */
    List<Pin> of(final double length, final DoubleUnaryOperator aside) {
        final int steps = (int) Math.max(1, Math.round(length / Math.max(LEAST, APART * speed * speed)));
        final double apart = length / steps;
        final double[] by = new double[steps + 1];
        for (int k = 0; k <= steps; k++) {
            by[k] = furthest(Math.max(0, (k - 0.5) * apart), Math.min(length, (k + 0.5) * apart), aside);
        }
        final double most = apart * apart / (4 * RADIUS * speed * speed);
        for (int k = 1; k <= steps; k++) {
            by[k] = gone(by[k], by[k - 1], most);
        }
        for (int k = steps - 1; k >= 0; k--) {
            by[k] = gone(by[k], by[k + 1], most);
        }
        final List<Pin> pins = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            pins.add(new Pin(k * apart, by[k], k == 0 || k == steps ? 0 : slope((by[k] - by[k - 1]) / apart,
                    (by[k + 1] - by[k]) / apart)));
        }
        return pins;
    }

    /** The furthest aside it is wanted from one place to another. */
    private double furthest(final double from, final double to, final DoubleUnaryOperator aside) {
        double furthest = 0;
        final int looks = (int) Math.ceil((to - from) / LOOKED);
        for (int k = 0; k <= looks; k++) {
            final double wanted = aside.applyAsDouble(from + (to - from) * k / looks);
            if (Math.abs(wanted) > Math.max(HAIR, Math.abs(furthest))) {
                furthest = wanted;
            }
        }
        return furthest;
    }

    /** What is wanted at a pin, or as much more as brings it near enough what it is at the {@code next} to go there. */
    private double gone(final double by, final double next, final double most) {
        return next > 0 && by >= 0 ? Math.max(by, next - most) : next < 0 && by <= 0 ? Math.min(by, next + most) : by;
    }

    /** How a road goes at a pin, by how it goes before and after it: level, where it turns back there. */
    private double slope(final double before, final double after) {
        return before * after <= 0 ? 0 : 2 * before * after / (before + after);
    }
}
