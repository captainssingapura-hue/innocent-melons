package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** How large a garden's ground is, in centimetres: so long and so wide. */
public record GardenSize(double length, double width) implements Scalar {

    public GardenSize {
        if (!(length >= 500 && width >= 500)) {
            throw new IllegalArgumentException("a garden is five metres each way at least");
        }
    }
}
