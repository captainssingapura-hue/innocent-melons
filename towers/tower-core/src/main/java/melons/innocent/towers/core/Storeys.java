package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** A tower's storeys: how many, and how high the lowest and each of the others is, floor to floor. */
public record Storeys(int count, double ground, double typical) implements Scalar {

    public Storeys {
        if (count < 2 || !(ground >= 250) || !(typical >= 250)) {
            throw new IllegalArgumentException("two storeys at least, each 2.5 m or more");
        }
    }
}
