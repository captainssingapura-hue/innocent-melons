package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A walker in the air, for a tick: the engine under the walking engine for one that stands on nothing. It is pulled
 * down as its world pulls and keeps the way it left the ground with: it has nothing to push against, so whatever
 * it is asked, its path is not bent. It may turn to face another way, which needs no push; and it may stretch its
 * feet a little off its path, which is the reach's own engine's to say ({@link Reach}). It is moved by the mean of
 * how it went and how it goes, so a tick lands exactly on the curve.
 *
 * <p>It lands where its feet have come onto a surface: one they have come down through, or one that has come up
 * under them as it went, as a slope does under a walker that jumps up it, whether it is itself rising or falling.
 * Meeting a surface so, along the way the surface faces, is landing on it; whatever it meets from the side or from
 * below is not this engine's to find, and bars it.
 *
 * @param saying its explanations, as the run's switch has them
 */
record InAir(Saying saying) {

    /** How near a surface its feet count as on it, in centimetres. */
    private static final double NEAR = 0.01;

    /** {@code before}, in the air and asked as {@code wish} says, so many {@code seconds} on. */
    Out stepped(final Walking before, final Wish wish, final double seconds) {
        final Standing now = before.standing();
        final Level level = new Level();
        final double yaw = now.yaw() + wish.turn();
        // nothing to push against: whatever it is asked, its way along the ground is the way it left with
        final Spot left = level.of(now.going());
        final Spot fallen = level.at(left, now.going().up() - before.gravity().pull() * seconds);
        // its feet, stretched a little off that path where it is asked to go
        final Spot reached = new Reach().of(before.walker(), now.reached(), wish, yaw, seconds);
        final Spot sought = now.feet().plus(now.going().plus(fallen).times(seconds / 2))
                .plus(reached.minus(now.reached()));
        // a ledge too high to come down on stops it as it would on foot: it goes on falling where it is
        final boolean barred = ledge(before, now.feet(), sought);
        final Spot to = barred ? level.at(now.feet(), sought.up()) : sought;
        final Spot kept = barred ? new Spot(0, 0, 0) : left;
        final Spot going = level.at(kept, fallen.up());
        // a surface its feet have come down through; or one that has come up under them as it went, which is no
        // higher over them than a step, or than a walker could have climbed in the way it went along the ground
        final double fell = Math.max(now.feet().up(), to.up()) - to.up();
        final double over = Math.max(before.walker().steps(),
                fell + level.of(to.minus(now.feet())).length() * before.walker().climbs());
        final Optional<Stood> met = before.under().under(level.at(to, to.up() + over), over + 2 * NEAR)
                .filter(stood -> stood.high() >= to.up() - NEAR);
        if (met.isEmpty()) {
            return new Out(new Standing(to, yaw, going, Optional.empty(), now.stride()).reaching(reached),
                    saying.of(() -> new Stride.Aloft(going.minus(now.going()), reached)), Optional.empty());
        }
        final Stood on = met.get();
        // on its feet where it came down, keeping its way along the ground and losing its fall
        return new Out(new Standing(level.at(to, on.high()), yaw, level.at(kept, on.going().up()),
                Optional.of(on.provider()), now.stride()),
                saying.of(() -> new Stride.CameDown(on.provider(), on.going().up() - going.up())),
                Optional.of(on.provider()));
    }

    /**
     * Whether going from {@code from} to {@code to} would put its feet under a ledge: a surface over where they
     * would be, higher than they could come down on and lower than its head. It is looked for under where its
     * middle would be and under where its leading foot would, half its stance and half a foot ahead of that the way
     * it goes, so that neither its middle nor its feet pass into the side of a thing lower than it is tall. On foot
     * the same is refused as a ledge too high to step up.
     */
    private boolean ledge(final Walking before, final Spot from, final Spot to) {
        final Level level = new Level();
        final Walker walker = before.walker();
        final Spot went = level.of(to.minus(from));
        if (went.length() < NEAR) {
            return false;
        }
        final double over = Math.max(walker.steps(), Math.max(from.up(), to.up()) - to.up()
                + went.length() * walker.climbs());
        final double ahead = (walker.sizes().stance() + walker.sizes().foot()) / 2;
        for (final Spot under : new Spot[] {to, to.plus(went.unit().times(ahead))}) {
            if (before.under().under(level.at(under, to.up() + walker.tall()), walker.tall() - over - NEAR)
                    .isPresent()) {
                return true;
            }
        }
        return false;
    }
}
