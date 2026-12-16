package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A place along a road, and how far to the left of where it runs there it is to run instead, in centimetres.
 *
 * @param s     how far along the road it is, as the road is
 * @param by    how far to the left; below nothing, to the right
 * @param slope how much further to the left for each length along
 */
record Pin(double s, double by, double slope) implements Scalar {

    /** Whether the road is to run there as it does. */
    boolean still() {
        return by == 0 && slope == 0;
    }
}
