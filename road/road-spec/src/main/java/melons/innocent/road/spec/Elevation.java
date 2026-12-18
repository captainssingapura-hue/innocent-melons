package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How high a road's surface lies along its line at a place: so high, from where heights are told from, wherever the
 * land is. A spec says it so, and not as so far over the ground or the sea's bed, so that what it says needs nothing
 * else to be known. In centimetres, up above nothing and down below it.
 *
 * @param up how high
 */
public record Elevation(double up) implements Scalar {

    public Elevation {
        Measure.INSTANCE.some(up, "an elevation");
    }
}
