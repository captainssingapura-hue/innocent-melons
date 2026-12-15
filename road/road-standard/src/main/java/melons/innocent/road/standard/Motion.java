package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How a class of road is driven.
 *
 * @param speed how fast it is designed for, in km/h
 * @param grip  how much of its weight a car may lean on its tyres sideways in a bend, at most
 */
public record Motion(double speed, double grip) implements Scalar {

    private static final double GRAVITY = 9.81;
    private static final double METRE = 100;

    public Motion {
        if (!(speed > 0) || !(grip > 0 && grip < 1)) {
            throw new IllegalArgumentException("a road is driven so fast, with some grip: " + speed + ", " + grip);
        }
    }

    /** The push sideways in a bend of {@code curvature}, for a centimetre, as a share of weight. */
    public double push(final double curvature) {
        final double v = speed / 3.6;
        return v * v * curvature * METRE / GRAVITY;
    }

    /** The tightest radius a bend banked {@code banking} percent may have, in centimetres. */
    public double tightest(final double banking) {
        return push(1) / (grip + banking / 100);
    }
}
