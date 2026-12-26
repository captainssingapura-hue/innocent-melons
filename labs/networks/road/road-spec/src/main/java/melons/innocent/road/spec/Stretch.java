package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * A stretch of a road whose carrier is stated.
 *
 * @param from    how far along the road it begins, in centimetres
 * @param to      how far along it ends
 * @param carrier what carries it
 */
public record Stretch(double from, double to, Carrier carrier) implements Scalar {

    public Stretch {
        Measure.INSTANCE.least(from, "where a stretch begins");
        Objects.requireNonNull(carrier, "carrier");
        if (!(to > from) || !Double.isFinite(to)) {
            throw new IllegalArgumentException("a stretch runs on from " + from + ", not to " + to);
        }
    }

    /** Whether any of it is {@code other}'s too. */
    public boolean over(final Stretch other) {
        return from < other.to && other.from < to;
    }
}
