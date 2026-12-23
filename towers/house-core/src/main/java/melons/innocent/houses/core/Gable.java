package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A roof of two slopes that meet in a ridge along the house's width, a gable at each end.
 *
 * @param pitch how steep each slope is, in degrees
 * @param eaves how far out it reaches past the posts, front and back, on the level
 * @param verge how far it reaches past the gables
 */
public record Gable(double pitch, double eaves, double verge) implements Scalar {

    public Gable {
        if (!(pitch >= 18) || !(pitch <= 45) || !(eaves >= 0) || !(verge >= 0)) {
            throw new IllegalArgumentException("a tiled roof is from 18 to 45 degrees steep, not " + pitch
                    + ", and reaches past its walls or to them");
        }
    }
}
