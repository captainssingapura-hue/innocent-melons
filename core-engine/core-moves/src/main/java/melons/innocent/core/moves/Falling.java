package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Fell;
import melons.innocent.core.subworld.FreeFall;

import java.util.Optional;

/**
 * Free fall among surroundings, and where it ends: the fall is {@link FreeFall}'s, and this says when the feet, going
 * down, have come to a surface or gone by it, the highest such, with room for the figure there. What bears a surface
 * under the feet does not hold the figure up before its surface does.
 *
 * @param limits what the figure manages
 * @param pull   how hard the place pulls, in centimetres a second each second
 */
public record Falling(Limits limits, double pull) {

    /** How near the surface feet that were on it are still over it, in centimetres. */
    private static final double NEAR = 0.01;

    /** How fast it is put clear of what it has come into, in centimetres a second, how finely a way is looked for, in
     * centimetres and degrees, and how much lower it is to be able to go at the least. */
    private static final double CLEARS = 300;
    private static final double APART = 1;
    private static final double ROUND = 45;
    private static final double UNDER = 2;

    /** {@code now} a tick later: falling still, or come down. */
    public SurfaceMoves.Came stepped(final Fell now, final Surroundings around, final double seconds) {
        // in the air a thing bars wherever it is, though what it passes over the edge of does not till it is under that
        if (!clear(around, now.feet(), 0)) {
            final Optional<Spot> out = out(around, now.feet(), 0);
            if (out.isPresent()) {
                return new SurfaceMoves.Came(Optional.empty(), Optional.of(put(now, out.get(), seconds)));
            }
        }
        final double rises = clear(around, now.feet(), 0) ? 0 : limits.steep();
        final FreeFall.Fallen fallen = new FreeFall().fallen(now, limits.figure(),
                box -> around.clear(box, now.feet(), limits.steps(), rises), pull, seconds);
        final boolean held = now.going().up() <= 0 && fallen.fell().going().up() == 0;
        final SurfaceMoves.Came came = come(now, fallen.fell(), around);
        if (held && came.now().isEmpty()) {
            // a part of it has come down on something its feet are past: it is put aside to where it can go down by
            // as much as it is about to fall, or a way would do that lets it go no lower
            final double falls = (pull * seconds - now.going().up()) * seconds;
            return out(around, now.feet(), Math.max(UNDER, falls)).map(way -> new SurfaceMoves.Came(Optional.empty(),
                    Optional.of(put(now, way, seconds)))).orElse(came);
        }
        return came;
    }

    /**
     * One end of a body a tick later, going straight down with nothing beside it to hold it up: what keeps the body
     * from going aside is asked of the whole of it.
     */
    public SurfaceMoves.Came sunk(final Fell now, final Surroundings around, final double seconds) {
        final double up = now.going().up() - pull * seconds;
        return come(now, new Fell(now.feet().plus(new Spot(0, (now.going().up() + up) / 2 * seconds, 0)),
                new Spot(0, up, 0)), around);
    }

    /** {@code now} put some of {@code way} aside, going nowhere over the ground. */
    private Fell put(final Fell now, final Spot way, final double seconds) {
        return new Fell(now.feet().plus(way.unit().times(Math.min(CLEARS * seconds, way.length()))),
                new Spot(0, now.going().up(), 0));
    }

    private boolean clear(final Surroundings around, final Spot feet, final double rises) {
        return limits.figure().fits(box -> around.clear(box, feet, limits.steps(), rises), feet);
    }

    /** The shortest way over the ground to where a body at {@code feet}, {@code lower}, is clear, if there is one. */
    private Optional<Spot> out(final Surroundings around, final Spot feet, final double lower) {
        for (double far = APART; far <= limits.figure().wide(); far += APART) {
            for (double round = 0; round < 360; round += ROUND) {
                final Spot way = new Spot(Math.sin(Math.toRadians(round)), 0, Math.cos(Math.toRadians(round)))
                        .times(far);
                if (clear(around, feet.plus(way), 0)
                        && clear(around, feet.plus(way).minus(new Spot(0, lower, 0)), 0)) {
                    return Optional.of(way);
                }
            }
        }
        return Optional.empty();
    }

    /** {@code fell}, a tick's fall from {@code now}, ended where its feet have come to a surface. */
    private SurfaceMoves.Came come(final Fell now, final Fell fell, final Surroundings around) {
        final Spot feet = fell.feet();
        final double down = now.feet().up() - feet.up();
        if (fell.going().up() <= 0 && down >= 0) {
            // a slope it goes toward has come up to meet it, and what it comes over within a step it stands on
            final double gone = Math.hypot(feet.across() - now.feet().across(), feet.along() - now.feet().along());
            final double met = gone > NEAR ? Math.max(gone * limits.steep(), limits.steps()) : NEAR;
            final Optional<Found> on = around.top(feet, now.feet().up() + met, down + met);
            if (on.isPresent()) {
                final Spot going = fell.going();
                return new SurfaceMoves.Came(Optional.of(new Going(new Spot(feet.across(), on.get().high(),
                        feet.along()), new Spot(going.across(), 0, going.along()), on.get())), Optional.empty());
            }
        }
        return new SurfaceMoves.Came(Optional.empty(), Optional.of(fell));
    }
}
