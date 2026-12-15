package melons.innocent.road.tracing;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Pose;

import java.util.Objects;

/**
 * An end of a road that is fixed: where its line is there, which way it heads, and how it bends.
 *
 * @param at        where, and which way
 * @param curvature how it bends, for a centimetre: to the right above nothing
 */
public record Fixed(Pose at, double curvature) implements Scalar {

    public Fixed {
        Objects.requireNonNull(at, "at");
    }

    /** It as a line being fitted starts: across, along, and its heading in radians. */
    double[] start() {
        return new double[] {at.x(), at.z(), Math.toRadians(at.heading())};
    }

    /** The place. */
    Trace.Place place() {
        return new Trace.Place(at.x(), at.z());
    }
}
