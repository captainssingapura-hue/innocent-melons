package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How a house is laid out on the ground: so many bays side by side across its front, how wide each is, and how deep the
 * house is through, all to the outer faces of its posts.
 */
public record Bays(int count, double bay, double deep) implements Scalar {

    public Bays {
        if (count < 1 || !(bay >= 250) || !(deep >= 300)) {
            throw new IllegalArgumentException("a house has a bay at least, 2.5 m wide or more and 3 m deep or more");
        }
    }
}
