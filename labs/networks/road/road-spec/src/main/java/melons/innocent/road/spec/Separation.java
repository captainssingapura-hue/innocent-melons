package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * One road of a network passing over another, without meeting it. Where, at what angle and how high, the two roads say
 * themselves; the room left is what the lower one keeps clear over it.
 *
 * @param name   what it is called, its own on its network
 * @param upper  the road going over, by name
 * @param lower  the road going under
 * @param near   about how far along the upper one, in centimetres, where the two cross more than once
 * @param bridge what carries the upper one over
 */
public record Separation(String name, String upper, String lower, Given<Double> near, Given<Carrier> bridge)
        implements Scalar {

    public Separation {
        Measure.INSTANCE.named(name, "a crossing of two roads");
        Measure.INSTANCE.named(upper, "the road over");
        Measure.INSTANCE.named(lower, "the road under");
        Measure.INSTANCE.least(near, "where two roads cross");
        Objects.requireNonNull(bridge, "bridge");
        if (upper.equals(lower)) {
            throw new IllegalArgumentException(upper + " passes over another road, not itself");
        }
        if (bridge.stated().filter(c -> c instanceof Carrier.Earthworks).isPresent()) {
            throw new IllegalArgumentException("a road is not carried over another on earthworks");
        }
    }
}
