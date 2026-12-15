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

    /** How near counts as at the same height, in centimetres. */
    private static final double NEAR = 1e-6;

    /**
     * {@code before}'s walker, in the air and come to {@code next}, landed on the first thing of {@code met} it
     * came down on; nothing, where it came down on none of them.
     */
    Optional<Out> of(final Walking before, final Standing next, final List<Collision> met) {
        final Level level = new Level();
        final Walker walker = before.walker();
        final String soles = new Bulk(walker).soles();
        final Spot from = before.standing().feet();
        // having met a thing from below, its own surface is asked for where the feet have come: it is stood on
        // there, the highest where several were met; one that offers no surface there, or one lower than its feet
        // already are, is not come onto
        Optional<Stood> highest = Optional.empty();
        for (final Collision collision : met) {
            final Spot pushes = collision.touch().pushes();
            final boolean below = collision.thing().equals(soles) && pushes.up() > 0
                    && level.of(pushes).length() <= pushes.up() * walker.climbs()
                    && next.going().minus(collision.touch().going()).dot(pushes) <= 0;
            final double over = Math.max(from.up(), next.feet().up()) + walker.steps();
            final Optional<Stood> top = below ? before.under().on(collision.with(), level.at(next.feet(), over),
                    over - next.feet().up() + NEAR).filter(stood -> stood.high() >= next.feet().up() - NEAR)
                    : Optional.empty();
            if (top.isPresent() && (highest.isEmpty() || top.get().high() > highest.get().high())) {
                highest = top;
            }
        }
        if (highest.isPresent()) {
            return Optional.of(down(next, level.at(next.feet(), highest.get().high()), highest.get().provider(),
                    highest.get().going().up()));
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

    /** The top of what was met under {@code feet}: no higher over them than a step, and no lower than they are. */
    private Optional<Stood> top(final Walking before, final Spot feet, final Collision collision) {
        final double steps = before.walker().steps();
        return before.under().on(collision.with(), new Level().at(feet, feet.up() + steps), steps + NEAR)
                .filter(stood -> stood.high() >= feet.up() - NEAR && stood.high() <= feet.up() + steps + NEAR);
    }

    /** On its feet at {@code feet} on {@code on}, keeping its way along the ground and going up only as that does. */
    private Out down(final Standing next, final Spot feet, final String on, final double rises) {
        final Level level = new Level();
        return new Out(next.onto(on, feet, level.at(level.of(next.going()), rises)),
                saying.of(() -> new Stride.CameDown(on, rises - next.going().up())), Optional.of(on));
    }
}
