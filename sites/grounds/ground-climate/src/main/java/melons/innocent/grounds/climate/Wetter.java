package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

/** How many times as much falls as does of itself, in every month. */
public record Wetter(double as) implements Scalar {

    public Wetter {
        if (!(as >= 0)) {
            throw new IllegalArgumentException("less than nothing cannot fall: " + as + " times as much");
        }
    }
}
