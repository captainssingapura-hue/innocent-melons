package melons.innocent.furniture;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How a street lamp stands, in centimetres: how high the underside of its head is over its foot, how far out from its
 * post its head reaches, and which way, toward more along (one) or less along (less than one).
 *
 * @param high   how high the face under its head is over its foot
 * @param reach  how far its head's middle is from its post's
 * @param toward the way it reaches along its own frame: one, or less than one
 */
public record Post(double high, double reach, double toward) implements Scalar {

    public Post {
        if (high <= 0 || reach < 0 || Math.abs(toward) != 1) {
            throw new IllegalArgumentException("a post stands up some way, reaches out no less than nothing, and"
                    + " one way or the other along: " + high + ", " + reach + ", " + toward);
        }
    }
}
