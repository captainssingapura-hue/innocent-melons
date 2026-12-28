package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Driven;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;

/**
 * How a machine lies on its road, as a frame of the world: its middle where that meets the road, headed as it heads, and
 * climbing and falling across as the road does under it.
 */
record Lying() {

    private static final double CM = 100;

    /** How {@code now} lies. */
    Frame frame(final Driven now) {
        final Lie lie = now.lie();
        final double heading = Math.toRadians(now.going().heading());
        final double off = heading - lie.heading();
        final double climb = lie.climb() * Math.cos(off) - lie.tilt() * Math.sin(off);
        final double falls = lie.tilt() * Math.cos(off) + lie.climb() * Math.sin(off);
        return frame(now.going().at(), heading, climb, falls);
    }

    /** How one on the road's middle, facing along it, lies there. */
    Frame frame(final Lie lie) {
        return frame(new Spot(lie.x() * CM, lie.up() * CM, lie.z() * CM), lie.heading(), lie.climb(), lie.tilt());
    }

    private Frame frame(final Spot at, final double heading, final double climb, final double falls) {
        final Turn rolled = new Turn(new Spot(0, 0, 1), -Math.atan(falls));
        final Turn pitched = new Turn(new Spot(1, 0, 0), -Math.atan(climb));
        return new Frame(at, rolled.then(pitched).then(new Turn(new Spot(0, 1, 0), heading)));
    }
}
