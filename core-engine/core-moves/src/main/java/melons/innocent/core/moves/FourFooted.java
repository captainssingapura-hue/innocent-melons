package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Fell;
import melons.innocent.core.subworld.Pacing;

import java.util.Optional;
import java.util.stream.DoubleStream;

/**
 * The engine for a long body on two pairs of feet. It goes wherever there is something for both pairs and room for the
 * whole of it: a pair is held by the surface under it, each foot to its side of the line as {@link Stance} has it, or,
 * crossing a gap it manages, by the gap's two sides. So at a gap or a step the front goes over first and the rear
 * follows when it comes there, and turning swings both. Where it cannot go, it goes aside if it only brushed what is
 * there, and else stands: it climbs nothing.
 *
 * <p>Off an edge its front goes out first, borne by the rest of it while its middle is over the ground. With its middle
 * gone past the edge that end falls, by the one free fall everything falls by ({@link Falling}), and the body tips and
 * slides off after it; with nothing under either end both fall, each till it comes down. An end goes straight down, and
 * may come down in the side of what it went off; wherever it finds itself where it could not have gone, and cannot
 * go on from, it is put clear of that by the shortest way, turned a little where it must be.
 *
 * @param body what it is and what it manages
 * @param pull how hard the place pulls, in centimetres a second each second
 */
public record FourFooted(Long body, double pull) {

    private static final double EASES = 8;
    private static final double STILL = 1e-6;
    /** Going aside: by how many degrees at a time it is tried, and how far round at most. */
    private static final double TURNED = 10;
    private static final double SLANT = 60;
    /** How far on there is to be somewhere to go for a way aside to be one, in centimetres for a body of its width. */
    private static final double ON = 0.25;
    /** How far apart places are looked at for the sides of a gap, of its width. */
    private static final double APART = 0.06;
    /** How much one end may be lower than the other, of the span; and how fast it slides off then, of it a second. */
    private static final double TIPS = 0.9;
    private static final double SLIDES = 2.5;
    /** How far the ground under its middle may be off the line through its ends for that to bear it, of the span. */
    private static final double BEARS = 0.12;

    /** How fast it is put clear of what it is in, in centimetres a second, and how finely a way is looked for. */
    private static final double CLEARS = 300;
    private static final double FINE = 1;
    private static final double FURTHER = 1.5;
    private static final double ROUND = 45;
    private static final double ABOUT = 20;
    /** How far it is put off what it would turn into, at most. */
    private static final double OFF = 5;

    /** {@code now} a tick later, asked to go {@code wanted} and to turn so many degrees, in {@code around}. */
    public OnFours stepped(final OnFours now, final Spot wanted, final double turn, final Surroundings around,
                           final double seconds) {
        final Reading reading = new Reading(around, body.limits());
        if (now.falling()) {
            return tipped(now, reading, seconds);
        }
        final OnFours turned = turn == 0 ? now : placed(now, now.middle(), now.yaw() + turn, now.facing(), reading)
                .filter(there -> there.front().held() || there.rear().held())
                .or(() -> nearest(now, now.yaw() + turn, OFF, reading)).orElse(now);
        final Spot going = now.going().plus(wanted.minus(now.going()).times(Math.min(1, EASES * seconds)));
        final double far = Math.hypot(going.across(), going.along()) * seconds;
        if (far < STILL) {
            return room(now, reading) ? still(turned) : out(turned, reading, seconds).orElseGet(() -> still(turned));
        }
        final Spot way = new Spot(going.across(), 0, going.along()).unit();
        return gone(turned, way, far, going, reading).or(() -> aside(turned, way, far, going, reading))
                .or(() -> stands(turned, reading) ? Optional.empty() : out(turned, reading, seconds))
                .orElseGet(() -> still(turned));
    }

    /** Whether it could have come to where it is: with a surface under both its ends, and room for all of it. */
    private boolean stands(final OnFours now, final Reading reading) {
        return placed(now, now.middle(), now.yaw(), now.facing(), reading)
                .filter(is -> is.front().held() && is.rear().held()).isPresent();
    }

    /** Some of the shortest way out of what it is in, to where it could stand: as it faces, or turned a little. */
    private Optional<OnFours> out(final OnFours now, final Reading reading, final double seconds) {
        return DoubleStream.of(0, ABOUT, -ABOUT)
                .mapToObj(about -> nearest(now, now.yaw() + about, body.span(), reading))
                .flatMap(Optional::stream).findFirst().map(there -> toward(now, there, Math.min(1,
                        CLEARS * seconds / there.middle().minus(now.middle()).length())));
    }

    /** It standing on both its ends and facing {@code yaw} about as near to where it is as it can, if within reach. */
    private Optional<OnFours> nearest(final OnFours now, final double yaw, final double reach, final Reading reading) {
        for (double far = FINE; far <= reach; far = far * FURTHER + FINE) {
            for (double round = 0; round < 360; round += ROUND) {
                final Spot way = new Spot(Math.sin(Math.toRadians(round)), 0, Math.cos(Math.toRadians(round)));
                final Optional<OnFours> there = placed(now, now.middle().plus(way.times(far)), yaw, way, reading)
                        .filter(is -> is.front().held() && is.rear().held());
                if (there.isPresent()) {
                    return there;
                }
            }
        }
        return Optional.empty();
    }

    /** {@code share} of the way from where it is to {@code there}, going nowhere of itself. */
    private OnFours toward(final OnFours now, final OnFours there, final double share) {
        return new OnFours(now.middle().plus(there.middle().minus(now.middle()).times(share)),
                now.yaw() + (there.yaw() - now.yaw()) * share, new Spot(0, 0, 0),
                share < 1 ? now.front() : there.front(), share < 1 ? now.rear() : there.rear());
    }

    private OnFours still(final OnFours now) {
        return new OnFours(now.middle(), now.yaw(), new Spot(0, 0, 0), now.front(), now.rear());
    }

    private Optional<OnFours> gone(final OnFours now, final Spot way, final double far, final Spot going,
                                   final Reading reading) {
        return placed(now, now.middle().plus(way.times(far)), now.yaw(), way, reading).map(there ->
                new OnFours(there.middle(), there.yaw(), going, there.front(), there.rear()));
    }

    /** A little aside of {@code way}, where it only brushes what is before it. */
    private Optional<OnFours> aside(final OnFours now, final Spot way, final double far, final Spot going,
                                    final Reading reading) {
        final double on = body.limits().figure().wide() * ON;
        for (double turned = TURNED; turned <= SLANT; turned += TURNED) {
            for (final int side : new int[] {1, -1}) {
                final double round = Math.toRadians(turned) * side;
                final Spot other = new Spot(way.across() * Math.cos(round) + way.along() * Math.sin(round), 0,
                        way.along() * Math.cos(round) - way.across() * Math.sin(round));
                if (held(now, now.middle().plus(other.times(on)), other, reading)) {
                    final double pace = going.length() * Math.cos(round);
                    final Optional<OnFours> there = gone(now, other, far * Math.cos(round), other.times(pace), reading);
                    if (there.isPresent()) {
                        return there;
                    }
                }
            }
        }
        return Optional.empty();
    }

    private boolean held(final OnFours now, final Spot middle, final Spot way, final Reading reading) {
        return placed(now, middle, now.yaw(), way, reading)
                .filter(there -> there.front().held() && there.rear().held()).isPresent();
    }

    /** It come, going {@code way}, to have its middle at {@code middle} and to face {@code yaw}, if it may be there. */
    public Optional<OnFours> placed(final OnFours from, final Spot middle, final double yaw, final Spot way,
                                    final Reading reading) {
        final OnFours there = new OnFours(middle, yaw, from.going(), from.front(), from.rear());
        final Spot ahead = there.facing().times(body.span() / 2);
        final Optional<Pair> front = pair(middle.plus(ahead), from.front(), there.facing(), way, reading);
        final Optional<Pair> rear = pair(middle.minus(ahead), from.rear(), there.facing(), way, reading);
        if (front.isEmpty() || rear.isEmpty()) {
            return Optional.empty();
        }
        final OnFours on = level(there, front.get(), rear.get());
        if (!on.front().held() || !on.rear().held()) {
            // one end out past an edge is borne while there is ground under its middle, as high as it goes
            final boolean borne = (on.front().held() || on.rear().held()) && borne(on, reading);
            final Pair.Is is = borne ? Pair.Is.HANGING : Pair.Is.FALLING;
            return Optional.of(level(there, on.front().held() ? on.front() : new Pair(on.front().high(), 0, is, 0),
                    on.rear().held() ? on.rear() : new Pair(on.rear().high(), 0, is, 0)));
        }
        return room(on, reading) ? Optional.of(on) : Optional.empty();
    }

    private OnFours level(final OnFours there, final Pair front, final Pair rear) {
        return new OnFours(new Spot(there.middle().across(), (front.high() + rear.high()) / 2, there.middle().along()),
                there.yaw(), there.going(), front, rear);
    }

    private boolean borne(final OnFours on, final Reading reading) {
        final double near = body.span() * BEARS;
        return reading.around().top(on.middle(), on.middle().up() + near, 2 * near).isPresent();
    }

    /** Whether the whole of it has room: at its front, up to its nose, midway, and at its rear. */
    private boolean room(final OnFours there, final Reading reading) {
        final double end = Math.max(0, (body.span() - body.limits().figure().wide()) / 2 + body.nose());
        // one end more than a step lower than the other, its belly is over the edge between them
        final boolean over = Math.abs(there.front().high() - there.rear().high()) > body.limits().steps();
        for (final double far : new double[] {end, 0, -end}) {
            if (!(over && far == 0) && !reading.around().fits(body.limits().figure(), there.along(far, body.span()))) {
                return false;
            }
        }
        return true;
    }

    /** How a pair of feet is under {@code spot}, come there from as it was: held, or past an edge where it may go. */
    private Optional<Pair> pair(final Spot spot, final Pair was, final Spot facing, final Spot way,
                                final Reading reading) {
        return footed(spot, was.high(), facing, reading).map(found -> new Pair(found.high(), 0))
                .or(() -> over(spot, was.high(), facing, reading))
                .or(() -> !was.held() || reading.falls(spot, was.high(), way) && open(spot, was.high(), way, reading)
                        ? Optional.of(new Pair(was.high(), 0, Pair.Is.HANGING, 0)) : Optional.empty());
    }

    /**
     * What a pair of feet at {@code spot} would stand on, with room over them for as much of the body as there is past
     * them: its whole breadth about them would reach further than its nose does, and whether all of it has room is
     * asked of the whole ({@link #room}).
     */
    private Optional<Found> footed(final Spot spot, final double high, final Spot facing, final Reading reading) {
        final Limits limits = body.limits();
        final double wide = Math.min(limits.figure().wide(), 2 * body.nose());
        return new Reading(reading.around(), new Limits(new Pacing.Figure(wide, limits.figure().tall(), limits.steps()),
                limits.climbs(), limits.gap(), limits.steep(), limits.stance())).footed(spot, high, facing);
    }

    /**
     * Whether there is room for the length of it on the way it goes: nothing it could have gone onto, nothing in the
     * way, and no gap it would only wedge its nose in before what lies lower beyond.
     */
    private boolean open(final Spot spot, final double high, final Spot way, final Reading reading) {
        final double steps = body.limits().steps();
        final double length = body.span() + 2 * body.nose();
        boolean gap = false;
        for (double far = 0; far <= length; far += body.limits().figure().wide() * APART) {
            final Spot there = spot.plus(way.times(far));
            final boolean low = reading.around().top(there, high - steps, length).isPresent();
            if (low && gap || reading.around().top(there, high + steps, 2 * steps).isPresent() || !reading.around()
                    .fits(body.limits().figure(), new Spot(there.across(), high, there.along()))) {
                return false;
            }
            gap = gap || !low;
        }
        return true;
    }

    /** Held over a gap by its two sides, where they are near enough to each other and about as high. */
    private Optional<Pair> over(final Spot spot, final double high, final Spot facing, final Reading reading) {
        final double gap = body.limits().gap();
        final double apart = body.limits().figure().wide() * APART;
        for (double before = apart; before <= gap; before += apart) {
            final Optional<Found> far = footed(spot.plus(facing.times(before)), high, facing, reading);
            if (far.isEmpty()) {
                continue;
            }
            for (double behind = apart; behind + before <= gap + 2 * apart; behind += apart) {
                final Optional<Found> near = footed(spot.minus(facing.times(behind)), high, facing, reading);
                if (near.isPresent()) {
                    final double rise = far.get().high() - near.get().high();
                    return Math.abs(rise) > body.limits().steps() ? Optional.empty()
                            : Optional.of(new Pair(near.get().high() + rise * behind / (before + behind),
                                    before < behind ? before : -behind));
                }
            }
            return Optional.empty();
        }
        return Optional.empty();
    }

    /**
     * Set down at {@code feet} facing {@code yaw} and going so, both its ends falling: each no lower than the surface
     * it is over, for on a slope the one end of a level body is in it.
     */
    public OnFours dropped(final Spot feet, final double yaw, final Spot going, final Surroundings around) {
        final Pair none = new Pair(feet.up(), 0, Pair.Is.FALLING, Math.min(0, going.up()));
        final OnFours there = new OnFours(feet, yaw, new Spot(going.across(), 0, going.along()), none, none);
        final Spot ahead = there.facing().times(body.span() / 2);
        return level(there, over(feet.plus(ahead), none, around), over(feet.minus(ahead), none, around));
    }

    private Pair over(final Spot spot, final Pair end, final Surroundings around) {
        final double half = body.span() / 2;
        return around.top(spot, end.high() + half, half).map(found -> new Pair(Math.max(end.high(), found.high()), 0,
                end.is(), end.up())).orElse(end);
    }

    /** A tick with one end falling or both: each that falls goes down by free fall till it comes to something. */
    private OnFours tipped(final OnFours now, final Reading reading, final double seconds) {
        final Falling falling = new Falling(body.limits(), pull);
        final boolean both = !now.front().held() && !now.rear().held();
        final double tips = body.span() * TIPS;
        Spot middle = now.middle();
        Spot going = now.going();
        if (both) {
            // nothing bears it: it keeps the way it was going, stopped by what it meets
            final SurfaceMoves.Came came = falling.stepped(new Fell(middle, new Spot(going.across(),
                    Math.min(now.front().up(), now.rear().up()), going.along())), reading.around(), seconds);
            final Spot there = came.left().map(Fell::feet).orElse(middle);
            going = came.left().map(Fell::going).orElse(new Spot(0, 0, 0));
            final Spot aside = new Spot(there.across(), middle.up(), there.along());
            middle = clear(now, aside, reading) || !clear(now, middle, reading) ? aside : middle;
        } else {
            // it slides after the end that is down, the faster of its own pace and a slide
            final Spot off = now.facing().times(now.front().held() ? -1 : 1);
            final boolean tipped = Math.abs(now.front().high() - now.rear().high()) >= tips - STILL;
            final double pace = tipped ? Math.max(going.dot(off), body.span() * SLIDES) : Math.max(0, going.dot(off));
            going = off.times(pace);
            final Spot slid = middle.plus(going.times(seconds));
            middle = clear(now, slid, reading) || !clear(now, middle, reading) ? slid : middle;
        }
        final OnFours there = new OnFours(middle, now.yaw(), new Spot(going.across(), 0, going.along()), now.front(),
                now.rear());
        final Spot ahead = now.facing().times(body.span() / 2);
        final Pair front = end(middle.plus(ahead), now.front(), now.rear(), there.facing(), falling, reading, seconds);
        final Pair rear = end(middle.minus(ahead), now.rear(), front, there.facing(), falling, reading, seconds);
        return level(there, front, rear);
    }

    /** Whether neither end of it that falls is in anything, its middle at {@code middle}. */
    private boolean clear(final OnFours now, final Spot middle, final Reading reading) {
        final Spot ahead = now.facing().times(body.span() / 2);
        return (now.front().held() || clear(middle.plus(ahead), now.front().high(), reading))
                && (now.rear().held() || clear(middle.minus(ahead), now.rear().high(), reading));
    }

    private boolean clear(final Spot spot, final double high, final Reading reading) {
        return reading.around().fits(body.limits().figure(), new Spot(spot.across(), high, spot.along()));
    }

    /** One end of it a tick on: held where it is held, or falling, and no lower than it tips from the {@code other}. */
    private Pair end(final Spot spot, final Pair was, final Pair other, final Spot facing, final Falling falling,
                     final Reading reading, final double seconds) {
        if (was.held()) {
            return footed(spot, was.high(), facing, reading).map(found -> new Pair(found.high(), 0))
                    .or(() -> over(spot, was.high(), facing, reading))
                    .orElseGet(() -> new Pair(was.high(), 0, Pair.Is.FALLING, 0));
        }
        final SurfaceMoves.Came came = falling.sunk(new Fell(new Spot(spot.across(), was.high(), spot.along()),
                new Spot(0, was.up(), 0)), reading.around(), seconds);
        if (came.now().isPresent()) {
            return new Pair(came.now().get().on().high(), 0);
        }
        // no lower than the body tips from its other end, if that is held up
        final Fell fell = came.left().orElseThrow();
        return new Pair(Math.max(fell.feet().up(), other.high() - body.span() * TIPS), 0, Pair.Is.FALLING,
                fell.going().up());
    }
}
