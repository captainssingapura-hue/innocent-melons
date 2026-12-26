package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Shapes;

import java.util.Optional;

/**
 * An ellipsoid: round every way, so far across, so far up and so far along through its middle, in centimetres. A
 * watermelon, an egg; and a ball, where it is as far each way. It has no face and no corner: it touches a flat thing
 * at the one spot of it that reaches furthest toward that thing.
 *
 * @param across how far across it is, side to side, through its middle
 * @param up     how high it is through its middle
 * @param along  how far along it is through its middle
 */
public record Ellipsoid(double across, double up, double along) implements ShapeImpl<Shapes.Ellipsoid> {

    /** How far over its outside a spot may be and still count as on it, in centimetres. */
    private static final double OVER = 2;

    public Ellipsoid {
        if (!(across > 0) || !(up > 0) || !(along > 0)) {
            throw new IllegalArgumentException("an ellipsoid of some size each way: " + across + ", " + up + ", "
                    + along);
        }
    }

    /** A ball so far across. */
    public Ellipsoid(final double across) {
        this(across, across, across);
    }

    @Override
    public Shapes.Ellipsoid kind() {
        return new Shapes.Ellipsoid();
    }

    @Override
    public double room() {
        return Math.PI * across * up * along / 6 / 1_000_000;
    }

    @Override
    public double reaches() {
        return Math.max(across, Math.max(up, along)) / 2;
    }

    @Override
    public double turnsHard(final Spot along, final double kilograms) {
        final double twentieth = kilograms / 20;
        return twentieth * (up * up + this.along * this.along) * along.across() * along.across()
                + twentieth * (across * across + this.along * this.along) * along.up() * along.up()
                + twentieth * (across * across + up * up) * along.along() * along.along();
    }

    /** How far its surface is from its middle the way {@code way} goes, in its own frame, {@code way} one long. */
    public double out(final Spot way) {
        final Spot scaled = new Spot(2 * way.across() / across, 2 * way.up() / up, 2 * way.along() / along);
        return 1 / scaled.length();
    }

    /** The spot of it, from its middle, that reaches furthest the {@code way} said, in its own frame. */
    public Spot furthest(final Spot way) {
        final Spot scaled = new Spot(way.across() * across / 2, way.up() * up / 2, way.along() * along / 2);
        final double length = scaled.length();
        return new Spot(scaled.across() * across / 2 / length, scaled.up() * up / 2 / length,
                scaled.along() * along / 2 / length);
    }

    @Override
    public Optional<Within> within(final Spot spot) {
        final double far = shrunk(spot).length();
        if (far >= 1 || far < 1e-9) {
            return Optional.empty();
        }
        final Spot out = facing(spot);
        return Optional.of(new Within(spot.times(1 / far).minus(spot).dot(out), out));
    }

    /** Its own outside, where the way down first meets it. */
    @Override
    public Optional<Topped> under(final Spot spot, final Spot down, final double reach) {
        // in half-widths it is a ball of one: where the way down first comes within one of the middle
        final Spot from = shrunk(spot);
        final Spot way = shrunk(down);
        final double along = way.dot(way);
        final double toward = from.dot(way);
        final double under = toward * toward - along * (from.dot(from) - 1);
        if (under < 0) {
            return Optional.empty();
        }
        final double below = (-toward - Math.sqrt(under)) / along;
        if (below < -OVER || below > reach) {
            return Optional.empty();
        }
        final Spot at = spot.plus(down.times(below));
        final Spot faces = facing(at);
        if (-faces.dot(down) <= 0) {
            return Optional.empty();
        }
        // it goes on, seen from above, as far as its outline is from the spot: where it turns under
        final Spot level = at.minus(down.times(at.dot(down)));
        final Spot aslant = faces.minus(down.times(faces.dot(down)));
        final double outline = level.length() < 1e-9
                ? out(aslant.length() < 1e-9 ? new Spot(1, 0, 0) : aslant.unit()) : out(level.unit());
        return Optional.of(new Topped(at, faces, Math.max(0, outline - level.length()), below));
    }

    /** A spot or a way measured in its half-widths. */
    private Spot shrunk(final Spot in) {
        return new Spot(2 * in.across() / across, 2 * in.up() / up, 2 * in.along() / along);
    }

    /** Which way it faces at a spot of it, or out from a spot within it: one long. */
    private Spot facing(final Spot at) {
        return new Spot(4 * at.across() / (across * across), 4 * at.up() / (up * up),
                4 * at.along() / (along * along)).unit();
    }
}
