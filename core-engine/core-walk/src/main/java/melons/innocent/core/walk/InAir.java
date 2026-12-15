package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A walker in the air: the engine under the walking engine that says how it goes with nothing under its feet. It
 * is on nothing, so it asks no surface. It goes as it left the ground and as the world pulls it, as if nothing
 * were in its way; what it then meets is the core's to find, from the things themselves, and what comes of a
 * meeting is the walking engine's correction: come down on from above it has landed, met from the side it is
 * barred, and under something it rises no further.
 *
 * <p>Nothing it is asked bends its way along the ground, there being nothing to push against; only its feet are
 * reached a little off its path ({@link Reach}).
 *
 * @param saying whether it explains what it works out
 */
record InAir(Saying saying) {

    /** {@code before}, in the air and asked as {@code wish} says, so many {@code seconds} on. */
    Out stepped(final Walking before, final Wish wish, final double seconds) {
        final Standing now = before.standing();
        final Level level = new Level();
        final double yaw = now.yaw() + wish.turn();
        // nothing to push against: whatever it is asked, its way along the ground is the way it left with
        final Spot going = level.at(level.of(now.going()), now.going().up() - before.gravity().pull() * seconds);
        // its feet, stretched a little off that path where it is asked to go
        final Spot reached = new Reach().of(before.walker(), now.reached(), wish, yaw, seconds);
        final Spot to = now.feet().plus(now.going().plus(going).times(seconds / 2))
                .plus(reached.minus(now.reached()));
        return new Out(new Standing(to, yaw, going, Optional.empty(), now.stride()).reaching(reached),
                saying.of(() -> new Stride.Aloft(going.minus(now.going()), reached)), Optional.empty());
    }
}
