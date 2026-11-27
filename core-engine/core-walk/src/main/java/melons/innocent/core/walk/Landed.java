package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Collision;

import java.util.List;
import java.util.Optional;

/**
 * Coming down: the engine under the walking engine that says whether a walker in the air has landed, from what
 * the core found it met. It asks no surface to find that out; a walker in the air is on nothing. Where its soles,
 * the narrow column under its middle, are pushed the way a surface it could stand on faces, upward and no steeper
 * than it climbs, and it was going into that surface, it has come down on what pushed it: the first such thing
 * along the way it went. It is then on its feet where it met it, keeping its way along the ground and losing its
 * fall, and from the next tick it walks on that thing's surface. What the rest of it meets from below is not
 * landed on: its legs' side over a thing's edge does not stand it there with its middle over nothing.
 *
 * <p>One thing a walker in the air may do without coming down on a thing from above: clip a ledge no higher than
 * its step, as a kerb caught mid-hop. That is met from the side, and would bar it; but its top is within a step
 * of its feet, so it is let on over it, and stood on the top once its middle is over it, as it would have stepped
 * up it on foot. Only then, having met the thing, is the thing's surface asked, for how high its top is.
 *
 * @param saying whether it explains what it works out
 */
record Landed(Saying saying) {

    /**
     * {@code before}'s walker, in the air and come to {@code next}, landed on the first thing of {@code met} it
     * came down on; nothing, where it came down on none of them.
     */
    Optional<Out> of(final Walking before, final Standing next, final List<Collision> met) {
        final Level level = new Level();
        final Walker walker = before.walker();
        final String soles = new Bulk(walker).soles();
        final Spot from = before.standing().feet();
        Optional<Collision> under = Optional.empty();
        for (final Collision collision : met) {
            final Spot pushes = collision.touch().pushes();
            final boolean below = collision.thing().equals(soles) && pushes.up() > 0
                    && level.of(pushes).length() <= pushes.up() * walker.climbs()
                    && next.going().minus(collision.touch().going()).dot(pushes) <= 0;
            if (below && (under.isEmpty() || collision.share() < under.get().share())) {
                under = Optional.of(collision);
            }
        }
        if (under.isPresent()) {
            final Collision on = under.get();
            // where it met it, lifted by however far into it the meeting was found
            final Spot there = from.plus(next.feet().minus(from).times(on.share()));
            final Spot feet = level.at(there, there.up() + Math.max(0, on.touch().deep()) / on.touch().pushes().up());
            return Optional.of(down(next, feet, on.with(), on.touch().going().up()));
        }
        // a ledge no higher than its step, met from the side: once its middle is over it, its top is stood on
        for (final Collision collision : met) {
            final Spot pushes = collision.touch().pushes();
            final boolean aside = pushes.up() >= 0 && level.of(pushes).length() > pushes.up() * walker.climbs();
            final Optional<Stood> top = aside ? top(before, next.feet(), collision) : Optional.empty();
            if (top.isPresent()) {
                return Optional.of(down(next, level.at(next.feet(), top.get().high()), collision.with(),
                        top.get().going().up()));
            }
        }
        return Optional.empty();
    }

    /**
     * Whether what was met from the side is only a ledge it clips: one whose top, a little further in than its
     * legs reach, is within a step of its feet. Such a ledge does not bar it.
     */
    boolean clipped(final Walking before, final Standing next, final Collision collision) {
        final Level level = new Level();
        final Spot aside = level.of(collision.touch().pushes());
        if (collision.touch().pushes().up() < 0 || aside.length() == 0) {
            return false;
        }
        final double in = new Bulk(before.walker()).legs().across() / 2 + 1;
        return top(before, next.feet().minus(aside.unit().times(in)), collision).isPresent();
    }

    /** The top of what was met, where it is under a step above {@code feet} and no further under than two steps. */
    private Optional<Stood> top(final Walking before, final Spot feet, final Collision collision) {
        final double steps = before.walker().steps();
        return before.under().under(new Level().at(feet, feet.up() + steps), steps)
                .filter(stood -> stood.provider().equals(collision.with()));
    }

    /** On its feet at {@code feet} on {@code on}, keeping its way along the ground and going up only as that does. */
    private Out down(final Standing next, final Spot feet, final String on, final double rises) {
        final Level level = new Level();
        return new Out(new Standing(feet, next.yaw(), level.at(level.of(next.going()), rises), Optional.of(on),
                next.stride()), saying.of(() -> new Stride.CameDown(on, rises - next.going().up())), Optional.of(on));
    }
}
