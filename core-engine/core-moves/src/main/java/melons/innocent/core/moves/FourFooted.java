package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * The engine for a long body on two pairs of feet. It goes wherever there is something for both pairs and room for the
 * whole of it: a pair is held by the surface under it, each foot to its side of the line as {@link Stance} has it, or,
 * crossing a gap it manages, by the gap's two sides. So at a gap or a step the front goes over first and the rear
 * follows when it comes there, and turning swings both. Where it cannot go, it goes aside if it only brushed what is
 * there, and else stands: it climbs nothing, and it does not walk off an edge.
 *
 * @param body what it is and what it manages
 */
public record FourFooted(Long body) {

    private static final double EASES = 8;
    private static final double STILL = 1e-6;
    /** Going aside: by how many degrees at a time it is tried, and how far round at most. */
    private static final double TURNED = 10;
    private static final double SLANT = 60;
    /** How far on there is to be somewhere to go for a way aside to be one, in centimetres for a body of its width. */
    private static final double ON = 0.25;
    /** How far apart places are looked at for the sides of a gap, of its width. */
    private static final double APART = 0.06;

    /** {@code now} a tick later, asked to go {@code wanted} and to turn so many degrees, in {@code around}. */
    public OnFours stepped(final OnFours now, final Spot wanted, final double turn, final Surroundings around,
                           final double seconds) {
        final Reading reading = new Reading(around, body.limits());
        final OnFours turned = turn == 0 ? now : held(now, now.middle(), now.yaw() + turn, reading).orElse(now);
        final Spot going = now.going().plus(wanted.minus(now.going()).times(Math.min(1, EASES * seconds)));
        final double far = Math.hypot(going.across(), going.along()) * seconds;
        if (far < STILL) {
            return new OnFours(turned.middle(), turned.yaw(), new Spot(0, 0, 0), turned.front(), turned.rear());
        }
        final Spot way = new Spot(going.across(), 0, going.along()).unit();
        return gone(turned, way, far, going, reading).or(() -> aside(turned, way, far, going, reading)).orElseGet(
                () -> new OnFours(turned.middle(), turned.yaw(), new Spot(0, 0, 0), turned.front(), turned.rear()));
    }

    private Optional<OnFours> gone(final OnFours now, final Spot way, final double far, final Spot going,
                                   final Reading reading) {
        return held(now, now.middle().plus(way.times(far)), now.yaw(), reading).map(there ->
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
                if (held(now, now.middle().plus(other.times(on)), now.yaw(), reading).isPresent()) {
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

    /** It come to have its middle at {@code middle} and to face {@code yaw}, if it is held there and there is room. */
    public Optional<OnFours> held(final OnFours from, final Spot middle, final double yaw, final Reading reading) {
        final OnFours there = new OnFours(middle, yaw, from.going(), from.front(), from.rear());
        final double half = body.span() / 2;
        final Spot facing = there.facing();
        final Optional<Pair> front = pair(middle.plus(facing.times(half)), from.front().high(), facing, reading);
        final Optional<Pair> rear = pair(middle.minus(facing.times(half)), from.rear().high(), facing, reading);
        if (front.isEmpty() || rear.isEmpty()) {
            return Optional.empty();
        }
        final OnFours on = new OnFours(new Spot(middle.across(), (front.get().high() + rear.get().high()) / 2,
                middle.along()), yaw, from.going(), front.get(), rear.get());
        return room(on, reading) ? Optional.of(on) : Optional.empty();
    }

    /** Whether the whole of it has room: at its front, up to its nose, midway, and at its rear. */
    private boolean room(final OnFours there, final Reading reading) {
        final double end = Math.max(0, (body.span() - body.limits().figure().wide()) / 2 + body.nose());
        for (final double far : new double[] {end, 0, -end}) {
            if (!reading.around().fits(body.limits().figure(), there.along(far, body.span()))) {
                return false;
            }
        }
        return true;
    }

    /** What holds a pair of feet under {@code spot}, come there from {@code high}, the body facing {@code facing}. */
    private Optional<Pair> pair(final Spot spot, final double high, final Spot facing, final Reading reading) {
        return reading.footed(spot, high, facing).map(found -> new Pair(found.high(), 0))
                .or(() -> over(spot, high, facing, reading));
    }

    /** Held over a gap by its two sides, where they are near enough to each other and about as high. */
    private Optional<Pair> over(final Spot spot, final double high, final Spot facing, final Reading reading) {
        final double gap = body.limits().gap();
        final double apart = body.limits().figure().wide() * APART;
        for (double before = apart; before <= gap; before += apart) {
            final Optional<Found> far = reading.footed(spot.plus(facing.times(before)), high, facing);
            if (far.isEmpty()) {
                continue;
            }
            for (double behind = apart; behind + before <= gap + 2 * apart; behind += apart) {
                final Optional<Found> near = reading.footed(spot.minus(facing.times(behind)), high, facing);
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
}
