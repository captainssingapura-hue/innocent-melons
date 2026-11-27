package melons.innocent.core.laid;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.ShapeImpl;
import melons.innocent.core.rest.Topped;
import melons.innocent.core.rest.Within;
import melons.innocent.core.sheet.Line;
import melons.innocent.physics.existences.Shapes;

import java.util.Optional;

/**
 * A solid laid along a line: so far along it, so far to each side of it, and so far over and under it. A ramp, a
 * deck of viaduct, a parapet, a beam under a deck; laid along a line that goes round and climbs, a spiral ramp for
 * as many turns as it has, in one piece. Its top may be crowned, higher along its middle than at its sides, as a
 * road is; and it may stand on a foot, its underside one level and not the line's, as an abutment does and a
 * ramp that is solid to the ground.
 *
 * <p>It answers what any shape is asked from the line it is laid along. A spot is found on the line: how far
 * along, how far aside, and how high over it, once for each time the line passes the spot. It is within the
 * solid where all three are between the solid's bounds, by the least of how far in it is from each; and the
 * solid's surface under a spot is its top on the pass nearest under the spot. Nothing is cut into pieces and
 * nothing is looked up.
 *
 * <p>Its own frame is its line's: the line says where it is. Aside is to the right of the way the line goes.
 *
 * @param line  the line it is laid along
 * @param from  where along the line it begins, in centimetres
 * @param to    where along the line it ends
 * @param left  its left side, so far aside of the line; less than nothing, to the line's left
 * @param right its right side
 * @param low   its underside, so far over the line; less than nothing, under it
 * @param high  its top at its sides, so far over the line
 * @param crown how much higher its top is along its middle than at its sides
 * @param foot  the level its underside is at, where it stands on a foot
 * @param reach how far it reaches, every way, found once
 */
public record Laid(Line line, double from, double to, double left, double right, double low, double high,
                   double crown, Optional<Double> foot, Reached reach) implements ShapeImpl<Shapes.Swept> {

    /** How many places along it are looked at to find how far it reaches. */
    private static final int LOOKS = 96;
    /** How little a line beside the solid's own may be drawn out and still be reckoned with. */
    private static final double LEAST = 1e-9;
    /** How many times further along and in height than aside a spot is still taken as near: a line on the inside
     *  of a bend is shorter than the solid's own, and its top climbs. */
    private static final double GENEROUS = 3;

    public Laid {
        if (line == null || !(to > from) || !(right > left) || !(high + crown > low) || foot == null
                || reach == null) {
            throw new IllegalArgumentException("a solid some way along a line, some way across and some way deep: "
                    + from + " to " + to + ", " + left + " to " + right + ", " + low + " to " + high);
        }
    }

    /** A solid with a flat top, its underside following its line. */
    public Laid(final Line line, final double from, final double to, final double left, final double right,
                final double low, final double high) {
        this(line, from, to, left, right, low, high, 0, Optional.empty(),
                new Reaching(LOOKS).of(line, from, to, left, right, low, high, Optional.empty()));
    }

    /** The same, its top so much higher along its middle than at its sides. */
    public Laid crowned(final double rise) {
        return new Laid(line, from, to, left, right, low, high, rise, foot,
                new Reaching(LOOKS).of(line, from, to, left, right, low, high + rise, foot));
    }

    /** The same, standing on a foot at {@code level}: its underside there, wherever its line is. */
    public Laid footed(final double level) {
        return new Laid(line, from, to, left, right, low, high, crown, Optional.of(level),
                new Reaching(LOOKS).of(line, from, to, left, right, low, high + crown, Optional.of(level)));
    }

    @Override
    public Shapes.Swept kind() {
        return new Shapes.Swept();
    }

    @Override
    public double room() {
        return (to - from) * (right - left) * (high + crown / 2 - low);
    }

    @Override
    public double reaches() {
        return reach.far();
    }

    @Override
    public double turnsHard(final Spot along, final double kilograms) {
        return kilograms * reach.far() * reach.far();
    }

    @Override
    public boolean near(final Spot spot, final double within) {
        if (!reach.near(spot, within)) {
            return false;
        }
        // within its bounds, it is found on the line once: near where it is near enough to some pass of it,
        // along, aside and in height, each taken generously so that nothing near is ever said to be far
        final double wide = GENEROUS * within;
        for (final Line.Abreast pass : line.abreast(spot.across(), spot.along())) {
            final double far = Math.max(from, Math.min(to, pass.far()));
            if (pass.far() >= from - wide && pass.far() <= to + wide && pass.aside() >= left - within
                    && pass.aside() <= right + within && spot.up() >= bottom(far) - wide
                    && spot.up() <= line.at(far).up() + high + crown + wide) {
                return true;
            }
        }
        return false;
    }

    /** How high its top is, so far along its line and so far aside. */
    public double top(final double far, final double aside) {
        final double half = (right - left) / 2;
        return line.at(far).up() + high + crown * (1 - Math.abs(aside - (left + right) / 2) / half);
    }

    /** How high its underside is, so far along its line. */
    public double bottom(final double far) {
        return foot.orElse(line.at(far).up() + low);
    }

    /** How much longer or shorter a line so far aside of its own is, for each centimetre along its own. */
    private double drawn(final double far, final double aside) {
        return Math.max(LEAST, 1 - aside * line.bends(far));
    }

    /** Which way its top faces, so far along and so far aside: square to its line's climb there. */
    private Spot faces(final double far, final double aside) {
        final double onward = line.grade(far) / drawn(far, aside);
        final double way = line.heading(far);
        return new Spot(-onward * Math.sin(way), 1, -onward * Math.cos(way)).unit();
    }

    @Override
    public Optional<Within> within(final Spot spot) {
        if (!reach.holds(spot)) {
            return Optional.empty();
        }
        for (final Line.Abreast pass : line.abreast(spot.across(), spot.along())) {
            final double far = pass.far();
            final double aside = pass.aside();
            if (far <= from || far >= to || aside <= left || aside >= right) {
                continue;
            }
            final double over = top(far, aside) - spot.up();
            final double under = spot.up() - bottom(far);
            // on a foot it is solid to what it stands on: a spot at the foot's own level is in it, and there is
            // no way out of it downward
            if (over <= 0 || under < 0 || under == 0 && foot.isEmpty()) {
                continue;
            }
            final double way = line.heading(far);
            final Spot onward = new Spot(Math.sin(way), 0, Math.cos(way));
            final Spot beside = new Spot(Math.cos(way), 0, -Math.sin(way));
            final Spot facing = faces(far, aside);
            Within nearest = new Within(over * facing.up(), facing);
            // its underside lies as its top does, so the way out through it is square to that: under a ramp
            // whose deck comes down ahead, the way out is down and back, which is what stops whoever walks on
            nearest = foot.isPresent() ? nearest : nearer(nearest, under * facing.up(), facing.times(-1));
            nearest = nearer(nearest, aside - left, beside.times(-1));
            nearest = nearer(nearest, right - aside, beside);
            nearest = nearer(nearest, (far - from) * drawn(far, aside), onward.times(-1));
            nearest = nearer(nearest, (to - far) * drawn(far, aside), onward);
            return Optional.of(nearest);
        }
        return Optional.empty();
    }

    /** {@code nearest}, or the way out so {@code deep} toward {@code out} where that is the shorter. */
    private Within nearer(final Within nearest, final double deep, final Spot out) {
        return deep < nearest.deep() ? new Within(deep, out) : nearest;
    }

    @Override
    public Optional<Topped> under(final Spot spot, final Spot down, final double reach) {
        if (down.up() > -1 + LEAST || !this.reach.over(spot)) {
            return Optional.empty();
        }
        Optional<Topped> nearest = Optional.empty();
        for (final Line.Abreast pass : line.abreast(spot.across(), spot.along())) {
            final double far = pass.far();
            final double aside = pass.aside();
            if (far < from || far > to || aside < left || aside > right) {
                continue;
            }
            final double below = spot.up() - top(far, aside);
            if (below < -LEAST || below > reach || nearest.isPresent() && nearest.get().below() <= below) {
                continue;
            }
            final double edge = Math.min(Math.min(aside - left, right - aside),
                    Math.min(far - from, to - far) * drawn(far, aside));
            nearest = Optional.of(new Topped(new Spot(spot.across(), top(far, aside), spot.along()),
                    faces(far, aside), edge, Math.max(0, below)));
        }
        return nearest;
    }
}
