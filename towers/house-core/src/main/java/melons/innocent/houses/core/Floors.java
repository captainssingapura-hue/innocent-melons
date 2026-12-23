package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** A house's storeys: one or two, and how high each is, from its floor to the floor or the tie beams over it. */
public record Floors(int count, double high) implements Scalar {

    public Floors {
        if (count < 1 || count > 2 || !(high >= 260) || !(high <= 400)) {
            throw new IllegalArgumentException("a house has one storey or two, each from 2.6 m to 4 m high");
        }
    }
}
