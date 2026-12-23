package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How tiles are laid on a slope: as nearly so as comes out whole over it.
 *
 * @param apart    how far apart the columns of pans are, middle to middle, a cover over the joint between every two
 * @param exposed  how much of each tile shows below the one that laps it, at the most
 * @param projects how far the lowest course reaches past the edge of the roof's deck
 */
public record Coursing(double apart, double exposed, double projects) implements Scalar {

    public Coursing {
        if (!(apart > 0) || !(exposed > 0) || !(projects >= 0)) {
            throw new IllegalArgumentException("tiles are laid some way apart, some of each showing");
        }
    }
}
