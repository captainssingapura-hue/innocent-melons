package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** A house's way in, clear of its surround: how wide and how high. There is no leaf to it yet. */
public record Doorway(double wide, double high) implements Scalar {

    public Doorway {
        if (!(wide >= 110) || !(high >= 210)) {
            throw new IllegalArgumentException("a way in is 1.1 m wide at least and 2.1 m high, not " + wide + " by "
                    + high);
        }
    }
}
