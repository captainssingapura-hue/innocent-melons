package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

/** Snow that has just fallen, so many centimetres deep wherever it is cold enough for all of it to fall as snow. */
public record Fresh(double deep) implements Scalar {

    public Fresh {
        if (!(deep >= 0)) {
            throw new IllegalArgumentException("snow is not less than nothing deep: " + deep);
        }
    }
}
