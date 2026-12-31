package melons.innocent.demos.roads.ride;

import java.util.Optional;
import java.util.OptionalDouble;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Build;
import melons.innocent.core.free.Moves;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.free.Round;

/**
 * Where a vehicle can be set down for it to be driven on from there: looked for from where it is outwards, one ring
 * round that after another, it heading as it does. It has room, where all its wheels are on what is there and nothing
 * comes into its bodywork; and it can be driven from there, where that leans little and there is a way before it or
 * behind it with no step in it, nothing on it and no slope too steep. So it is not left in a ditch, whose bottom is as
 * level as any road.
 *
 * @param down     how it is set down
 * @param furthest how far off it is looked for, in metres
 */
record Nearest(SetDown down, double furthest) {

    private static final double CM = 100;
    /** How far it is looked for from where it is in trouble, in metres. */
    private static final double FURTHEST = 80;
    /** How far apart the rings are near by, in metres, and by what share further off. */
    private static final double APART = 1;
    private static final double WIDER = 1.25;
    /** How many spots of a ring are looked at, at least, and how far apart at most, in metres. */
    private static final int ROUND = 12;
    private static final double BETWEEN = 4;
    /** How far what is under a wheel may be from where it stands; what is under its bodywork, over that, in metres. */
    private static final double WHEEL = 0.2;
    private static final double UNDER = 0.25;
    /** How far apart what is under it and on its way is looked at, in metres, and the most it rises or falls so. */
    private static final double EACH = 0.5;
    private static final double STEP = 0.28;
    /** How long a way it needs, in metres, and how much it may lean, as its cosine. */
    private static final double WAY = 10;
    private static final double LEANS = Math.cos(Math.toRadians(25));
    /** Under how many parts of what goes straight up it is looked at whether the sky is open, and what may be there. */
    private static final int SIDES = 8;
    private static final double UNDER_IT = 2.5;
    /** How far to and fro it is moved for what is within its bodywork to be found, in metres. */
    private static final double STIRRED = 0.25;

    /** For one in trouble, not to be taken far. */
    Nearest(final SetDown down) {
        this(down, FURTHEST);
    }

    /** The nearest one to where {@code now} is; nothing, where there is none so near. */
    Optional<Rough> to(final Rough now, final Build build) {
        double far = 0;
        while (far <= furthest) {
            final int spots = far == 0 ? 1 : (int) Math.max(ROUND, Math.ceil(2 * Math.PI * far / BETWEEN));
            for (int k = 0; k < spots; k++) {
                final double way = 2 * Math.PI * k / spots;
                final Optional<Rough> there = at(now, build, new Spot(far * Math.sin(way), 0, far * Math.cos(way)));
                if (there.filter(one -> one.over().up() > LEANS && !wet(one, 0, 0) && sky(one)
                        && room(one) && way(one)).isPresent()) {
                    return there;
                }
            }
            far = Math.max(far + APART, far * WIDER);
        }
        return Optional.empty();
    }

    /** Whether nothing reaches over it that it would go up into, trees least of all. */
    private boolean sky(final Rough it) {
        final double reach = down.car().open();
        for (int k = 0; reach > 0 && k <= 2 * SIDES; k++) {
            final double off = reach * (k % 2 + (k == 0 ? 0 : 1)) / 2;
            final double way = Math.PI * k / SIDES;
            final Spot at = own(it, off * Math.sin(way), off * Math.cos(way));
            final double high = at.up() + UNDER_IT;
            if (down.tops(at.across() * CM, at.along() * CM, (high + FURTHEST) * CM) > high * CM) {
                return false;
            }
        }
        return true;
    }

    /** One of {@code build} just where {@code now} is, where it has room there, whether it can be driven on or not. */
    Optional<Rough> here(final Rough now, final Build build) {
        return at(now, build, new Spot(0, 0, 0)).filter(this::room);
    }

    private Optional<Rough> at(final Rough now, final Build build, final Spot off) {
        return down.standing(build, now.nought().plus(off), now.ahead(), now.moves().at().up(), off.length());
    }

    /** Whether {@code it} and all it draws stand on all their wheels with nothing in their bodywork. */
    private boolean room(final Rough it) {
        return it.all().stream().allMatch(this::alone);
    }

    private boolean alone(final Rough it) {
        final Build build = it.build();
        final boolean stands = build.corners().stream().map(corner -> corner.at().plus(build.middle())).allMatch(at ->
                Math.abs(over(it, at.across(), at.along())) < WHEEL);
        return stands && bare(it) && clear(it);
    }

    /** Whether what is under it nowhere comes up into it. */
    private boolean bare(final Rough it) {
        final Bounds fills = it.build().fills().round();
        final Spot middle = it.build().middle();
        final double left = fills.least().across() / CM + middle.across();
        final double wide = fills.most().minus(fills.least()).across() / CM;
        final double back = fills.least().along() / CM + middle.along();
        final double longs = fills.most().minus(fills.least()).along() / CM;
        final int rows = (int) Math.ceil(longs / EACH);
        final int files = (int) Math.ceil(wide / EACH);
        for (int row = 0; row <= rows; row++) {
            for (int file = 0; file <= files; file++) {
                if (over(it, left + wide * file / files, back + longs * row / rows) > UNDER) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Whether nothing that stands there is within its bodywork: stirred a little to and fro, it touches none. */
    private boolean clear(final Rough it) {
        final Round round = down.around().of(it, 0);
        final Spot stirred = it.ahead().times(STIRRED);
        final Moves back = new Moves(it.moves().at().minus(stirred), it.moves().turned());
        final Moves on = new Moves(it.moves().at().plus(stirred), it.moves().turned());
        return round.met(it.build().bulk(), back, on).isEmpty() && round.met(it.build().bulk(), on, back).isEmpty();
    }

    /** Whether there is a way before it or behind it: from its wheels on, so that none begins past what is in it. */
    private boolean way(final Rough it) {
        final double half = it.build().fills().round().most().across() / CM;
        return even(it, 0, 1, half) || even(it, -it.build().wheelbase(), -1, half);
    }

    /** Whether the way from {@code from} on, ahead or back, has no step in it as wide as the vehicle is. */
    private boolean even(final Rough it, final double from, final int on, final double half) {
        for (int beside = -1; beside <= 1; beside++) {
            double last = high(it, beside * half, from).orElse(Double.NaN);
            for (double gone = EACH; gone <= WAY; gone += EACH) {
                final double next = high(it, beside * half, from + on * gone).orElse(Double.NaN);
                if (!(Math.abs(next - last) < STEP) || wet(it, beside * half, from + on * gone)) {
                    return false;
                }
                last = next;
            }
        }
        return true;
    }

    private boolean wet(final Rough it, final double across, final double along) {
        final Spot at = own(it, across, along);
        return down.wet().at(at.across() * CM, at.along() * CM);
    }

    /** How much higher what is there is than what it would stand on, at a spot of its own; far, where nothing is. */
    private double over(final Rough it, final double across, final double along) {
        final Spot at = own(it, across, along);
        return high(it, across, along).orElse(Double.POSITIVE_INFINITY) - at.up() + down.dropped();
    }

    private OptionalDouble high(final Rough it, final double across, final double along) {
        final Spot at = own(it, across, along);
        return down.high(at, Math.max(at.up(), it.moves().at().up()) + Math.abs(along));
    }

    private Spot own(final Rough it, final double across, final double along) {
        return it.nought().plus(it.moves().turned().turned(new Spot(across, 0, along)));
    }
}
