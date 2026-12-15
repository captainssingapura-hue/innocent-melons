package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Climbing;
import melons.innocent.core.subworld.Fell;

import java.util.List;
import java.util.Optional;

/**
 * The engine for a figure on its feet: each tick the surface ahead is read, or the reading kept, the moves it makes
 * available are worked out, and the figure follows its surface, stepping as it goes, until it comes to where some
 * other move begins; there the controller says whether it takes that, and one taken is seen through to its landing. A
 * move that leaves the surface is only said: the figure is free fall's from there.
 *
 * @param limits     what the figure manages
 * @param controller who picks
 */
public record SurfaceMoves(Limits limits, Controller controller) {

    /** How quickly it comes to the speed asked on a surface that grips fully, a second. */
    private static final double EASES = 10;
    /** How far ahead it reads: so many times its height, or as far as it comes in so long, where that is more. */
    private static final double AHEAD = 1.2;
    private static final double SECONDS = 0.5;
    /** How much of what it reads is to be left for it not to read again. */
    private static final double LEFT = 0.5;
    /** How much of that it reads while it turns, when the reading is good for one tick only. */
    private static final double TURNING = 0.3;
    /** How much its feet rise or sink for the way gone, and how fast standing, in centimetres a second. */
    private static final double RISES = 1.5;
    private static final double SETTLES = 90;
    /** How slowly a gap is crossed at the slowest, of its height a second; how far in over its far edge it lands. */
    private static final double SLOWEST = 0.8;
    private static final double IN = 0.5;
    /** A climb: how long to take hold, in seconds, and then how fast, in centimetres a second. */
    private static final double HOLD = 0.5;
    private static final double CLIMBS = 150;
    /** Going aside: by how many degrees at a time it is tried, how far round at most, and how far is only a slant. */
    private static final double TURNED = 10;
    private static final double ROUND = 80;
    private static final double SLANT = 60;
    /** How much further on there is to be somewhere to stand for a way aside to be one, of its width. */
    private static final double ON = 0.25;
    private static final double STILL = 1e-6;

    /**
     * What a tick came to: one of the two.
     *
     * @param now  the figure, if it is still going over surfaces
     * @param left how it left them, if it did
     */
    public record Came(Optional<Going> now, Optional<Fell> left) {

        private Came(final Going now) {
            this(Optional.of(now), Optional.empty());
        }
    }

    /** The moves available to {@code now}, as last read. */
    public List<Move> available(final Going now) {
        return now.ahead().map(section -> new Available(limits).of(section)).orElse(List.of());
    }

    /** {@code now} a tick later, asked to go {@code wanted} over the ground, in {@code around}. */
    public Came stepped(final Going now, final Spot wanted, final Surroundings around, final double seconds) {
        if (now.under().isPresent()) {
            return new Came(carried(now, now.under().get(), seconds));
        }
        final double share = Math.min(1, EASES * now.on().footing().grip() * seconds);
        final Spot going = now.going().plus(wanted.minus(now.going()).times(share));
        final double far = Math.hypot(going.across(), going.along()) * seconds;
        if (far < STILL) {
            return new Came(settled(now, now.stood(), new Spot(0, 0, 0), now.on(), now.ahead(), seconds));
        }
        final Spot way = new Spot(going.across(), 0, going.along()).unit();
        final Reading reading = new Reading(around, limits);
        final double ahead = Math.max(limits.figure().tall() * AHEAD, far / seconds * SECONDS);
        final Optional<Section> kept = now.ahead().filter(read -> read.serves(now.stood(), way, ahead * LEFT));
        if (kept.isPresent()) {
            final Optional<Going> on = followed(now, going, kept.get(), reading, seconds);
            if (on.isPresent()) {
                return new Came(on.get());
            }
        }
        // not read, or come to where the reading says something else begins, which is looked at again from here
        final boolean turning = now.ahead().filter(read -> !read.goes(way)).isPresent();
        final Section section = reading.read(now.stood(), now.on(), way, turning ? ahead * TURNING : ahead);
        return followed(now, going, section, reading, seconds).map(Came::new)
                .orElseGet(() -> met(now, going, section, reading, seconds));
    }

    /** A tick further on along {@code section}, where that is following its surface and no more. */
    private Optional<Going> followed(final Going now, final Spot going, final Section section, final Reading reading,
                                     final double seconds) {
        final double at = section.along(now.stood()) + Math.hypot(going.across(), going.along()) * seconds;
        if (at > section.followed()) {
            return Optional.empty();
        }
        final Spot next = section.at(at, now.on().high());
        return reading.footed(next, now.on().high(), section.way())
                .map(on -> settled(now, next, going, on, Optional.of(section), seconds));
    }

    /** Come to where its surface is not simply followed: the move that begins there, or aside, or standing. */
    private Came met(final Going now, final Spot going, final Section section, final Reading reading,
                     final double seconds) {
        final double far = Math.hypot(going.across(), going.along()) * seconds;
        // come to something too narrow it stands, and does not edge along to where it would fall off beside it
        final Optional<Spot> aside = section.stops().filter(why -> why == Stretch.Why.NARROW).isPresent()
                ? Optional.empty() : aside(now, section.way(), reading, far);
        final boolean slant = aside.isPresent() && aside.get().minus(now.stood()).length()
                >= far * Math.cos(Math.toRadians(SLANT)) - STILL;
        final Optional<Move> next = new Available(limits).of(section).stream()
                .filter(move -> !(move instanceof Move.Follow || move instanceof Move.Step)).findFirst();
        if (next.isPresent() && controller.takes(next.get(), slant)) {
            return begun(now, going, section, next.get(), far);
        }
        if (aside.isPresent()) {
            final Spot gone = aside.get().minus(now.stood());
            final Optional<Found> on = reading.footed(aside.get(), now.on().high(), gone.unit());
            return new Came(settled(now, aside.get(), gone.times(1 / seconds), on.orElse(now.on()), Optional.empty(),
                    seconds));
        }
        return new Came(settled(now, now.stood(), new Spot(0, 0, 0), now.on(), Optional.of(section), seconds));
    }

    /** {@code move} begun, from where along {@code section} it begins. */
    private Came begun(final Going now, final Spot going, final Section section, final Move move, final double far) {
        final Spot from = section.at(move.begins(), now.on().high());
        return switch (move) {
            case Move.Stride stride -> new Came(new Going(now.feet(), going, now.on(), Optional.of(
                    new Going.Under.Across(new Striding(now.stood(), section.at(stride.lands() + IN,
                            stride.onto().high()), stride.onto(), 0))), Optional.of(section)));
            case Move.Climb climb -> {
                final double high = climb.onto().high();
                yield new Came(new Going(now.feet(), new Spot(0, 0, 0), now.on(), Optional.of(new Going.Under.Up(
                        new Climbing(from, section.at(climb.lands() + IN, high), climb.onto().on().provider(),
                                HOLD + (high - from.up()) / CLIMBS, 0), climb.onto())), Optional.of(section)));
            }
            default -> new Came(Optional.empty(), Optional.of(new Fell(
                    section.at(section.along(now.stood()) + far, now.on().high()), going)));
        };
    }

    /** Where it comes to going as little aside of {@code way} as gets it past, slower the more aside, if anywhere. */
    private Optional<Spot> aside(final Going now, final Spot way, final Reading reading, final double far) {
        for (double turned = TURNED; turned <= ROUND; turned += TURNED) {
            for (final int side : new int[] {1, -1}) {
                final double round = Math.toRadians(turned) * side;
                final Spot other = new Spot(way.across() * Math.cos(round) + way.along() * Math.sin(round), 0,
                        way.along() * Math.cos(round) - way.across() * Math.sin(round));
                final Spot there = now.stood().plus(other.times(far * Math.cos(round)));
                if (reading.footed(there, now.on().high(), other).isPresent() && reading.footed(now.stood().plus(
                        other.times(limits.figure().wide() * ON)), now.on().high(), other).isPresent()) {
                    return Optional.of(there);
                }
            }
        }
        return Optional.empty();
    }

    /** At {@code next} on {@code on}, its feet gone some of the way to that surface's height. */
    private Going settled(final Going before, final Spot next, final Spot going, final Found on,
                          final Optional<Section> ahead, final double seconds) {
        final double gone = Math.hypot(next.across() - before.feet().across(), next.along() - before.feet().along());
        final double most = Math.max(gone * RISES, SETTLES * seconds);
        final double high = before.feet().up() + Math.clamp(on.high() - before.feet().up(), -most, most);
        return new Going(new Spot(next.across(), high, next.along()), new Spot(going.across(), 0, going.along()), on,
                Optional.empty(), ahead);
    }

    /** A move under way a tick further on, or done and the figure on what it came onto. */
    private Going carried(final Going now, final Going.Under under, final double seconds) {
        return switch (under) {
            case Going.Under.Across across -> {
                final double pace = Math.max(Math.hypot(now.going().across(), now.going().along()),
                        limits.figure().tall() * SLOWEST);
                final Striding further = across.striding().stepped(pace, seconds);
                yield further.over() ? new Going(further.feet(), now.going(), further.onto())
                        : new Going(further.feet(), now.going(), now.on(),
                                Optional.of(new Going.Under.Across(further)), now.ahead());
            }
            case Going.Under.Up up -> {
                final Climbing further = up.climbing().stepped(seconds);
                yield further.over() ? new Going(further.feet(), now.going(), up.onto())
                        : new Going(further.feet(), now.going(), now.on(),
                                Optional.of(new Going.Under.Up(further, up.onto())), now.ahead());
            }
        };
    }
}
