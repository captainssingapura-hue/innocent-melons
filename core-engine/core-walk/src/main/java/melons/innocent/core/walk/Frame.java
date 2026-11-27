package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;

/**
 * A walker's own frame, in the world: which way is ahead of it, and which to its right.
 *
 * @param ahead the way it faces, one long, along the ground
 * @param right the way to its right
 */
record Frame(Spot ahead, Spot right) {

    /** The frame of a walker facing {@code yaw} degrees, as a compass has them. */
    Frame(final double yaw) {
        this(new Spot(Math.sin(Math.toRadians(yaw)), 0, Math.cos(Math.toRadians(yaw))),
                new Spot(Math.cos(Math.toRadians(yaw)), 0, -Math.sin(Math.toRadians(yaw))));
    }

    /** A way of the world, as it lies in the walker's frame: across to its right, up, along ahead. */
    Spot own(final Spot way) {
        return new Spot(way.dot(right), way.up(), way.dot(ahead));
    }

    /** A spot so far ahead of and to the right of {@code from}, in the world. */
    Spot at(final Spot from, final double far, final double aside) {
        return from.plus(ahead.times(far)).plus(right.times(aside));
    }
}
