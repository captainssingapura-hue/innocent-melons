package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** How much of a tower is built: nothing of it, all of it, or so much between. */
public record Built(double share) implements Scalar {

    public Built {
        if (!(share >= 0 && share <= 1)) {
            throw new IllegalArgumentException("built so much of one: " + share);
        }
    }
}
