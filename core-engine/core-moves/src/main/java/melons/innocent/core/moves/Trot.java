package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Sets the feet of a long body down as it goes: each stays on its spot till it is lifted, the two across from each
 * other together, and comes down ahead of where it belongs by as much as the body goes on over it. So they are where
 * the ground is, on planks and on the sides of a gap, and slide nowhere. They only follow the body; where it can go is
 * {@link FourFooted}'s to say.
 *
 * @param body   what it is
 * @param around what is round it
 */
public record Trot(Long body, Surroundings around) {

    private static final int FEET = 4;
    /** How long a foot is off the ground, in seconds. */
    private static final double SWINGS = 0.16;
    /** How far a foot may be from where it belongs before it is lifted, going and standing, of the span. */
    private static final double LAGS = 0.06;
    private static final double EVEN = 0.02;
    private static final double SLOW = 5;
    /** How far to each side of the line a foot is set where there is ground, and how high it is lifted, of the span. */
    private static final double ASIDE = 0.21;
    private static final double LIFTS = 0.13;

    /** All four down where they belong under {@code on}. */
    public Paws set(final OnFours on) {
        return new Paws(IntStream.range(0, FEET).mapToObj(foot -> new Paws.Paw(home(on, foot, new Spot(0, 0, 0))))
                .toList());
    }

    /** The feet a tick later, the body now {@code on}. */
    public Paws stepped(final Paws now, final OnFours on, final double seconds) {
        final double pace = on.going().length();
        final Spot lead = on.going().times(SWINGS / 2);
        final boolean all = now.feet().stream().allMatch(Paws.Paw::down);
        final int first = all ? furthest(now, on) : -1;
        final double lags = (pace > SLOW ? LAGS : EVEN) * body.span();
        final boolean lift = first >= 0 && off(now, on, first) > lags;
        return new Paws(IntStream.range(0, FEET).mapToObj(foot -> {
            final Paws.Paw paw = now.feet().get(foot);
            if (!(foot < 2 ? on.front() : on.rear()).held()) {
                return new Paws.Paw(hangs(on, foot));
            }
            // the front left goes with the rear right, and the front right with the rear left
            if (paw.down() && !(lift && (foot == first || foot == FEET - 1 - first))) {
                return paw;
            }
            final Spot from = paw.down() ? paw.at() : paw.from();
            final double swung = Math.min(1, (paw.down() ? 0 : paw.swung()) + seconds / SWINGS);
            // where it comes down is followed as the body turns and changes its pace, till it is down
            final Spot to = home(on, foot, lead.plus(on.going().times(SWINGS * (1 - swung))));
            final Spot over = from.plus(to.minus(from).times(swung));
            final double lifted = Math.sin(Math.PI * swung) * LIFTS * body.span();
            final double clears = Math.max(from.up(), to.up()) - Math.max(over.up(), Math.min(from.up(), to.up()));
            return swung >= 1 ? new Paws.Paw(to) : new Paws.Paw(over.plus(new Spot(0, lifted
                    + clears * Math.sin(Math.PI * swung), 0)), from, to, swung);
        }).toList());
    }

    private int furthest(final Paws now, final OnFours on) {
        int furthest = 0;
        for (int foot = 1; foot < FEET; foot++) {
            furthest = off(now, on, foot) > off(now, on, furthest) ? foot : furthest;
        }
        return furthest;
    }

    private double off(final Paws now, final OnFours on, final int foot) {
        final Spot from = now.feet().get(foot).at().minus(home(on, foot, new Spot(0, 0, 0)));
        return Math.hypot(from.across(), from.along());
    }

    /** Where a foot of an end that nothing holds up is: under its hip, as low as that end is. */
    private Spot hangs(final OnFours on, final int foot) {
        final Spot facing = on.facing();
        final Spot line = on.middle().plus(facing.times((foot < 2 ? 1 : -1) * body.span() / 2));
        final double aside = (foot % 2 == 0 ? -1 : 1) * ASIDE * body.span();
        return new Spot(line.across() + facing.along() * aside, (foot < 2 ? on.front() : on.rear()).high(),
                line.along() - facing.across() * aside);
    }

    /** Where a foot belongs under {@code on} with {@code lead} besides, as high as the ground is there. */
    private Spot home(final OnFours on, final int foot, final Spot lead) {
        final boolean front = foot < 2;
        final int side = foot % 2 == 0 ? -1 : 1;
        final Pair pair = front ? on.front() : on.rear();
        final Spot facing = on.facing();
        final Spot line = on.middle().plus(facing.times((front ? 1 : -1) * body.span() / 2 + pair.rest()));
        // led no further than there is ground for it: a lead that comes out over a gap is not taken
        return ground(on, line.plus(lead), pair.high(), side).or(() -> ground(on, line, pair.high(), side))
                .orElseGet(() -> new Spot(line.across(), pair.high(), line.along()));
    }

    /** The ground for a foot beside {@code line}: out where its leg hangs, or where the stance has it go. */
    private Optional<Spot> ground(final OnFours on, final Spot line, final double high, final int side) {
        final Spot facing = on.facing();
        final Spot right = new Spot(facing.along(), 0, -facing.across());
        return under(line.plus(right.times(side * ASIDE * body.span())), high).or(() ->
                new Reading(around, body.limits()).feet(line, high, facing).flatMap(feet ->
                        under(line.plus(right.times(side < 0 ? feet.left() : feet.right())), high)));
    }

    private Optional<Spot> under(final Spot spot, final double high) {
        final double steps = body.limits().steps();
        return around.top(spot, high + steps, 2 * steps)
                .map(found -> new Spot(spot.across(), found.high(), spot.along()));
    }
}
