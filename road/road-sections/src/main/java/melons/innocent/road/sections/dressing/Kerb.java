package melons.innocent.road.sections.dressing;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A kerb: a raised edge just outside the pavement.
 *
 * @param wide how wide it is, in centimetres
 * @param high how high its top is over the edge of the pavement
 */
public record Kerb(double wide, double high) implements Scalar {

    public Kerb {
        if (!(wide > 0 && high > 0)) {
            throw new IllegalArgumentException("a kerb is some way wide and high: " + wide + ", " + high);
        }
    }
}
