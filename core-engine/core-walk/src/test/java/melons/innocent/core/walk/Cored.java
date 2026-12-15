package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Collision;
import melons.innocent.core.rest.Touch;
import melons.innocent.core.step.Explained;
import melons.innocent.core.tick.Tick;

import java.util.List;
import java.util.Optional;

/**
 * The core's part, played for a test that has no world: a walker looks no wider than what it stands on, and in
 * the air asks no surface at all, so something must
 * say what it met. Here the only thing there is to meet is the surface the test stands its walker on. Where the
 * walker's feet have come under that surface having been over it, its soles met it from below, so far along the
 * way as they crossed it; where the surface stands higher there than the walker could have climbed in the way it
 * went along the ground, it is a ledge's side, met square to the way it went. What comes of either is the walking
 * engine's own correction, as it is in a world.
 *
 * @param walks the walking engine
 */
record Cored(Walks walks) {

    /** {@code before} stepped by the engine and, not on its jets, put right for the surface it met. */
    Explained<Walker, Walking, Stride> simulated(final Walking before, final Tick tick, final List<Wish> wishes) {
        final Explained<Walker, Walking, Stride> stepped = walks.simulated(before, tick, wishes);
        final Standing next = stepped.state().standing();
        final Spot from = before.standing().feet();
        final Spot to = next.feet();
        final Optional<Stood> top = top(before, to);
        if (next.flying() || top.isEmpty() || to.up() >= top.get().high() - 1e-9) {
            return stepped;
        }
        final Level level = new Level();
        final Stood met = top.get();
        final Bulk bulk = new Bulk(before.walker());
        final double was = top(before, from).map(Stood::high).orElse(met.high());
        final Spot along = level.of(to.minus(from));
        final boolean side = from.up() < met.high() - 1e-9
                && met.high() - was > along.length() * before.walker().climbs() + 1e-6;
        if (side) {
            return walks.correctionS1(before, tick, stepped, List.of(new Collision(before.walker().name(),
                    met.provider(), 0, bulk.stands(from, next.yaw()),
                    new Touch(from, along.unit().times(-1), 0, met.provider()).carried(met.going()))));
        }
        final double over = Math.max(0, from.up() - was);
        final double share = over / (over + met.high() - to.up());
        final Spot at = from.plus(to.minus(from).times(share));
        return walks.correctionS1(before, tick, stepped, List.of(new Collision(bulk.soles(), met.provider(), share,
                bulk.stands(at, next.yaw()),
                new Touch(at, met.faces(), Math.max(0, was - from.up()), met.provider()).carried(met.going()))));
    }

    /** The surface over or under {@code feet}, however far. */
    private Optional<Stood> top(final Walking walking, final Spot feet) {
        return walking.under().under(new Level().at(feet, 1e6), 2e6);
    }
}
