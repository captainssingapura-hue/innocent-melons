package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * The jump: the engine under the walking engine for a walker on its feet that is asked to jump. All that a jump is
 * is here and nowhere else, so it can be made finer by itself: no other engine knows how a walker leaves the
 * ground, only that afterwards it is in the air, going some way.
 *
 * <p>A jump is gathered and then let go. While it is asked, the walker gathers itself, and goes on as it was going;
 * when it is asked no longer, it leaps. A jump is one push of the legs, and the legs have only so much to give: a
 * budget of energy to each kilogram of the walker, which is what its description says of its jump, as the speed of
 * a standing jump straight up. How much of the budget a jump has is by how long it was gathered: asked and let go
 * at once, a hop with a share of it; gathered for a while, all of it.
 *
 * <p>The push is shared between two ways. Along the ground it goes toward the going the walker is asked for, by
 * what it lacks of that, and takes at most half of what the jump has; upward goes all that is left. So a walker
 * standing still and asked straight up puts all of it upward; standing still and asked ahead, it shares it, and
 * rises less to go forward; and already going as it is asked, it lacks nothing along the ground, puts all of it
 * upward, and the going it had carries it far.
 *
 * <p>It is reckoned against what the walker stands on: off a wagon, it keeps the wagon's way besides; and off a
 * slope it was going up or down, it keeps how fast it was rising or falling with the slope, so the push takes it
 * as far off the slope as it would off level ground.
 *
 * @param saying its explanations, as the run's switch has them
 */
record Leap(Saying saying) {

    /** How much of what a jump has may go along the ground, of one. */
    private static final double ALONG = 0.5;
    /** How much of the budget a jump let go at once has, of one; and how long gathering takes to have all of it. */
    private static final double HOP = 0.4;
    private static final double FULL = 0.7;

    /** Whether a walker standing so and asked as {@code wish} says leaps now: gathered, and asked no longer. */
    boolean lets(final Standing now, final Wish wish) {
        return !wish.jump() && now.gathered() > 0;
    }

    /** {@code out}, the walker having gathered itself for so many {@code seconds} more than {@code now} says. */
    Out gathering(final Out out, final Standing now, final double seconds) {
        return new Out(out.next().gathering(now.gathered() + seconds), out.why(), out.landed());
    }

    /** How much of the budget a jump gathered for so many {@code seconds} has, of one. */
    double share(final double seconds) {
        return HOP + (1 - HOP) * Math.min(1, seconds / FULL);
    }

    /** How far a walker that has gathered itself for so many {@code seconds} is crouched, of one. */
    double crouched(final double seconds) {
        return Math.max(0, Math.min(1, seconds / FULL));
    }

    /** {@code before}, standing on {@code on}, facing {@code yaw} and asked as {@code wish} says, as it leaves. */
    Out stepped(final Walking before, final Wish wish, final Stood on, final double yaw) {
        final Walker walker = before.walker();
        final Standing now = before.standing();
        final Level level = new Level();
        final double share = share(now.gathered());
        final double budget = share * walker.jumps() * walker.jumps() / 2;
        final Spot own = level.of(now.going().minus(on.going()));
        // what it lacks of the going it is asked for; nothing, asked nowhere: then the push is straight up
        final Spot lacks = wish.going() ? wish.wanted(walker, yaw).minus(own) : new Spot(0, 0, 0);
        final double most = Math.sqrt(2 * budget * ALONG);
        final Spot along = lacks.length() > most ? lacks.unit().times(most) : lacks;
        final double up = Math.sqrt(2 * (budget - along.dot(along) / 2));
        // going along a slope it was rising or falling with it already, and leaves with that besides
        final Spot leaves = own.plus(along);
        final double climbed = -(on.faces().across() * leaves.across() + on.faces().along() * leaves.along())
                / on.faces().up();
        final Spot going = level.at(leaves.plus(level.of(on.going())), up + climbed + on.going().up());
        return new Out(new Standing(now.feet(), yaw, going, Optional.empty(), now.stride()),
                saying.of(() -> new Stride.Jumped(on.provider(), share, budget, along, up)), Optional.empty());
    }
}
