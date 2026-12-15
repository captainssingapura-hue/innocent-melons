package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * The jets: the engine under the walking engine for a walker its jets carry. All that flying is, is here and
 * nowhere else, so it can be made finer by itself.
 *
 * <p>It is a held hover, as simple as flying can be, for getting about a scene to try things: the walker goes as
 * it is asked and stays where it is when it is asked nothing, as a drone does. The world's pull has no part in
 * it, so it flies alike on any globe. Its going over the ground is eased toward what it is asked, ahead and aside
 * alike, as fast as its gear carries it, or a quarter of that where it is not asked to run; its climbing is eased
 * toward how much it is asked to climb or sink. Sinking onto a surface, it is on its feet there and its jets are
 * off.
 *
 * @param saying its explanations, as the run's switch has them
 */
record Jets(Saying saying) {

    /** How quickly it comes to the going asked: a share of what is left, each second. */
    private static final double HOLD = 4;
    /** How fast it climbs or sinks at most, in centimetres a second; and how much slower it goes, not at a run. */
    private static final double LIFT = 800;
    private static final double GENTLY = 0.25;
    /** How near a surface its feet count as on it, in centimetres. */
    private static final double NEAR = 0.01;

    /** {@code before}, carried by its jets and asked as {@code wish} says, so many {@code seconds} on. */
    Out stepped(final Walking before, final Wish wish, final double seconds) {
        final Standing now = before.standing();
        final Level level = new Level();
        final double yaw = now.yaw() + wish.turn();
        final Gear gear = now.gear().shifted(wish.shift());
        final double top = gear.fastest() * (wish.run() ? 1 : GENTLY);
        final Spot asked = level.at(wish.heading(yaw, wish.ahead() * top, wish.aside() * top), wish.lift() * LIFT);
        final Spot going = now.going().plus(asked.minus(now.going()).times(1 - Math.exp(-HOLD * seconds)));
        final Spot to = now.feet().plus(now.going().plus(going).times(seconds / 2));
        final double from = Math.max(now.feet().up(), to.up());
        final Optional<Stood> met = going.up() >= 0 ? Optional.empty()
                : before.under().under(level.at(to, from + NEAR), from - to.up() + 2 * NEAR)
                        .filter(stood -> stood.high() >= to.up() - NEAR);
        if (met.isEmpty()) {
            // level or climbing, it lifts over whatever is no higher than a step above its feet
            final double steps = before.walker().steps();
            final double over = before.under().under(level.at(to, to.up() + steps), steps).map(Stood::high)
                    .orElse(to.up());
            return new Out(new Standing(level.at(to, Math.max(to.up(), over)), yaw, going, Optional.empty(),
                    now.stride()).flown(true, gear), saying.of(() -> new Stride.Jetted(gear, asked, going)),
                    Optional.empty());
        }
        final Stood on = met.get();
        // down on something: on its feet there, its jets off, keeping its way along the ground
        return new Out(new Standing(level.at(to, on.high()), yaw, level.at(going, on.going().up()),
                Optional.of(on.provider()), now.stride()).flown(false, gear),
                saying.of(() -> new Stride.CameDown(on.provider(), on.going().up() - going.up())),
                Optional.of(on.provider()));
    }
}
