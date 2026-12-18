package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** One layer a pitch is laid in: what it is of, and how thick, in centimetres. */
public record Layer(Ground of, double thick) implements Scalar {

    public Layer {
        if (of == Ground.NOTHING || !(thick > 0)) {
            throw new IllegalArgumentException("a layer is of some ground, and of some thickness");
        }
    }
}
