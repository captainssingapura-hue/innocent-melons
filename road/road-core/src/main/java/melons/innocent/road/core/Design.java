package melons.innocent.road.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What a road is designed for, as far as its transitions' lengths need it: the speed it is driven at, in kilometres an
 * hour, and how wide its carriageway is, in centimetres.
 *
 * @param speed the design speed, km/h
 * @param width the carriageway's width, cm
 */
public record Design(double speed, double width) implements Scalar {

    private static final double REACTION = 2.5;
    private static final double METRE = 100;

    public Design {
        if (!(speed > 0) || !Double.isFinite(speed)) {
            throw new IllegalArgumentException("a road is designed for a speed above nothing, not " + speed);
        }
        if (!(width > 0) || !Double.isFinite(width)) {
            throw new IllegalArgumentException("a carriageway has a width, not " + width);
        }
    }

    /** Its speed in metres a second. */
    public double metresASecond() {
        return speed / 3.6;
    }

    /** How far ahead a driver at its speed must see to stop, in centimetres: reacting, then braking. */
    public double sight() {
        return METRE * (0.278 * speed * REACTION + 0.039 * speed * speed / 3.4);
    }
}
