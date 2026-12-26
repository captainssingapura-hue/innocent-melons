package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How a building and its groundwork are joined: the lowest so much of the one is within the topmost so much of the
 * other, as if set in it. It is the same for a building of any kind on groundwork of any kind, and the only room two
 * things that are built have in common. A building has its ground floor's top at nothing, and goes down so far under.
 */
public record Glue() implements Scalar {

    private static final double THICK = 30;

    /** How thick it is, in centimetres. */
    public double thick() {
        return THICK;
    }
}
