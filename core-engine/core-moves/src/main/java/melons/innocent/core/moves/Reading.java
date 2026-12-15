package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Footing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Reads the surface ahead into a {@link Section}. It goes along the way asked a few centimetres at a time from the
 * surface the figure is on, taking at each place the highest surface no more than a step over or under the last that
 * has room for the figure, is not too steep and holds both its feet, one to each side of the line or both beside it,
 * though there be nothing under the line itself; where there is none it finds the edge to a fraction of a centimetre,
 * and looks on over it, as far as the figure could get across, for the first place there is something to stand on that
 * is within its reach. So where one thing's top ends and another's begins is nothing to it.
 *
 * @param around what is round the figure
 * @param limits what the figure manages
 */
public record Reading(Surroundings around, Limits limits) {

    /** How far apart places are looked at, of the figure's height; and how finely an edge is found, in centimetres. */
    private static final double APART = 0.027;
    private static final double FINE = 0.25;
    /** How much more than the steepest slope a surface goes up between two places to be a riser, in centimetres. */
    private static final double RISER = 0.5;
    private static final double ROUNDED = 1e-9;

    /** The surface ahead of {@code feet}, which are on {@code on}, along {@code way} for {@code far}. */
    public Section read(final Spot feet, final Found on, final Spot way, final double far) {
        final List<Stretch> read = new ArrayList<>();
        final double apart = limits.figure().tall() * APART;
        final Line line = new Line(feet, way);
        double begun = 0;
        double at = 0;
        Found first = on;
        Found last = on;
        while (at < far) {
            final double next = Math.min(far, at + apart);
            final Optional<Found> there = footed(line.at(next), last.high(), way);
            if (there.isPresent()) {
                final double by = there.get().high() - last.high();
                if (Math.abs(by) > (next - at) * limits.steep() + RISER) {
                    read.add(new Stretch.Curve(begun, next, first, last));
                    read.add(new Stretch.Riser(next, by));
                    begun = next;
                    first = there.get();
                }
                last = there.get();
                at = next;
                continue;
            }
            final double edge = edge(line, at, next, last);
            last = footed(line.at(edge), last.high(), way).orElse(last);
            read.add(new Stretch.Curve(begun, edge, first, last));
            final Optional<Stretch.Gap> gap = over(line, edge, last);
            if (gap.isEmpty()) {
                read.add(new Stretch.End(edge, why(line, edge, last)));
                return new Section(feet, way, far, read);
            }
            read.add(gap.get());
            at = gap.get().to();
            begun = at;
            first = gap.get().onto();
            last = first;
        }
        if (far > begun) {
            read.add(new Stretch.Curve(begun, far, first, last));
        }
        return new Section(feet, way, far, read);
    }

    /**
     * What the figure would stand on at {@code spot}, come there from a surface {@code high}, going {@code way}: the
     * surface under the line where there is one, and else, its feet being on two things with nothing between, as high
     * as midway between them.
     */
    public Optional<Found> footed(final Spot spot, final double high, final Spot way) {
        final Optional<Stance.Feet> feet = feet(spot, high, way);
        if (feet.isEmpty()) {
            return Optional.empty();
        }
        return under(spot, high, way).or(() -> between(foot(spot, feet.get().left(), high, way),
                        foot(spot, feet.get().right(), high, way)))
                .filter(found -> around.fits(limits.figure(), up(spot, found.high())));
    }

    /** Where the figure's feet go at {@code spot}, going {@code way}, if they go anywhere there. */
    public Optional<Stance.Feet> feet(final Spot spot, final double high, final Spot way) {
        return limits.stance().on(aside -> foot(spot, aside, high, way));
    }

    /** What a foot so far to the right of {@code spot} is on, going {@code way}. */
    private Optional<Found> foot(final Spot spot, final double aside, final double high, final Spot way) {
        return under(spot.plus(new Spot(way.along(), 0, -way.across()).times(aside)), high, way);
    }

    /** The surface within a step of {@code high} at {@code spot}, not too steep. */
    private Optional<Found> under(final Spot spot, final double high, final Spot way) {
        return around.top(spot, high + limits.steps(), 2 * limits.steps())
                .filter(found -> found.footing().rises(way) <= 0 || upright(found));
    }

    /** One foot's surface and the other's as one, midway between them, gripping as the worse of them does. */
    private Optional<Found> between(final Optional<Found> left, final Optional<Found> right) {
        if (left.isEmpty() || right.isEmpty()) {
            return Optional.empty();
        }
        final Footing one = left.get().footing();
        final Footing other = right.get().footing();
        return Optional.of(new Found(left.get().on(), new Footing((one.high() + other.high()) / 2,
                Math.min(one.grip(), other.grip()), one.faces().plus(other.faces()).unit())));
    }

    /** The furthest place to stand between one that is, {@code from}, and one that is not, {@code to}. */
    private double edge(final Line line, final double from, final double to, final Found last) {
        double in = from;
        double out = to;
        while (out - in > FINE) {
            final double middle = (in + out) / 2;
            if (footed(line.at(middle), last.high(), line.way()).isPresent()) {
                in = middle;
            } else {
                out = middle;
            }
        }
        return in;
    }

    /** What is beyond the last place to stand, {@code edge}, where there is something to come onto within reach. */
    private Optional<Stretch.Gap> over(final Line line, final double edge, final Found last) {
        final double apart = limits.figure().tall() * APART;
        final double furthest = edge + limits.gap() + limits.figure().wide() / 2;
        double out = edge;
        double in = Math.min(furthest, edge + apart);
        while (landing(line, in, last.high()).isEmpty()) {
            if (in >= furthest) {
                return Optional.empty();
            }
            out = in;
            in = Math.min(furthest, in + apart);
        }
        while (in - out > FINE) {
            final double middle = (in + out) / 2;
            if (landing(line, middle, last.high()).isPresent()) {
                in = middle;
            } else {
                out = middle;
            }
        }
        final Found onto = landing(line, in, last.high()).orElseThrow();
        final double high = Math.max(last.high(), onto.high());
        return Optional.of(new Stretch.Gap(edge, in, onto.high() - last.high(), barred(line, edge, in, high),
                around.fits(limits.figure(), up(line.at(edge), high)), onto, why(line, edge, last)));
    }

    /** What the figure could come onto so far along: within a step as ever, or the lowest it could climb onto. */
    private Optional<Found> landing(final Line line, final double at, final double high) {
        final Spot spot = line.at(at);
        return footed(spot, high, line.way()).or(() -> around.between(spot, high + limits.steps(),
                        high + limits.climbs()).stream().filter(this::upright)
                .filter(found -> around.fits(limits.figure(), up(spot, found.high()))).findFirst());
    }

    /** Whether a surface is one to stand on, whichever way it is gone over: no steeper than is gone up. */
    private boolean upright(final Found found) {
        return found.footing().faces().up() >= Math.cos(Math.atan(limits.steep())) - ROUNDED;
    }

    /** Whether a body going straight from one place to another, {@code high} all the way, meets anything. */
    private boolean barred(final Line line, final double from, final double to, final double high) {
        final double apart = limits.figure().tall() * APART;
        for (double at = from + apart; at < to; at += apart) {
            if (!around.fits(limits.figure(), up(line.at(at), high))) {
                return true;
            }
        }
        return false;
    }

    /** Why there is nowhere to stand just past {@code edge}. */
    private Stretch.Why why(final Line line, final double edge, final Found last) {
        final Spot spot = line.at(edge + 2 * FINE);
        final Optional<Found> there = around.top(spot, last.high() + limits.steps(), 2 * limits.steps());
        if (there.isPresent() && around.fits(limits.figure(), up(spot, there.get().high()))) {
            return upright(there.get()) ? Stretch.Why.NARROW : Stretch.Why.STEEP;
        }
        if (there.isPresent() || !around.fits(limits.figure(), up(spot, last.high()))) {
            return Stretch.Why.BARRED;
        }
        return falls(line, edge, last.high()) ? Stretch.Why.DROP : Stretch.Why.NARROW;
    }

    /**
     * Whether a body at {@code spot}, where nothing holds it, going {@code way} from something {@code high}, would go
     * down there or a little further on: it has room there, and what is before it is neither a surface nor a gap too
     * narrow to take it.
     */
    public boolean falls(final Spot spot, final double high, final Spot way) {
        return around.top(spot, high + limits.steps(), 2 * limits.steps()).isEmpty()
                && around.fits(limits.figure(), up(spot, high)) && falls(new Line(spot, way), 0, high);
    }

    /** Whether a body gone past {@code edge} would go down: not over a gap too narrow to take it. */
    private boolean falls(final Line line, final double edge, final double high) {
        final double tall = limits.figure().tall();
        for (double at = edge + tall * APART; at <= edge + limits.figure().wide(); at += tall * APART) {
            if (down(line.at(at), high)) {
                return true;
            }
        }
        return false;
    }

    /** Whether a body at {@code spot} has room to go down by its own height, or as far as something to stand on. */
    private boolean down(final Spot spot, final double high) {
        final double steps = limits.steps();
        for (double depth = steps + RISER; depth <= limits.figure().tall(); depth += steps) {
            final Spot feet = up(spot, high - depth);
            if (around.top(spot, high, depth).isPresent()) {
                return true;
            }
            if (!limits.figure().fits(box -> around.clear(box, feet, steps, 0), feet)) {
                return false;
            }
        }
        return true;
    }

    private Spot up(final Spot spot, final double high) {
        return new Spot(spot.across(), high, spot.along());
    }

    /**
     * A straight way over the ground.
     *
     * @param from where it begins
     * @param way  the way it goes, one long
     */
    private record Line(Spot from, Spot way) {

        Spot at(final double along) {
            return from.plus(way.times(along));
        }
    }
}
