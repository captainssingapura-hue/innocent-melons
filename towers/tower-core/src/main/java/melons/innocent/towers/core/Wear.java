package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** How far a tower has gone to ruin: so much of its glass is broken, which panes by {@code seed}. */
public record Wear(double broken, long seed) implements Scalar {

    public Wear {
        if (!(broken >= 0 && broken <= 1)) {
            throw new IllegalArgumentException("so much of its glass, of one: " + broken);
        }
    }
}
