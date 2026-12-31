package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What a place is called and how far it reaches.
 *
 * @param name what it is called
 * @param wide how far it reaches from west to east, in metres, its middle in the middle
 * @param deep how far from south to north
 */
public record Extent(String name, double wide, double deep) implements Scalar {

    public Extent {
        if (name == null || !(wide > 0 && deep > 0 && Double.isFinite(wide) && Double.isFinite(deep))) {
            throw new IllegalArgumentException("no place is " + wide + " m by " + deep + " m");
        }
    }
}
