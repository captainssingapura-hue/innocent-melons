package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** Each window of a house: how wide and how high its opening is, and how high over the floor its sill. */
public record Windows(double wide, double high, double sill) implements Scalar {

    public Windows {
        if (!(wide >= 30) || !(high >= 30) || !(sill >= 40)) {
            throw new IllegalArgumentException("a window has some size, its sill 40 cm up or more");
        }
    }
}
