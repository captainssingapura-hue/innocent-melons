package melons.innocent.core.surface;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Ellipsoid;
import melons.innocent.physics.existences.Surfaces;

import java.util.Optional;

/**
 * A round thing as a provider: the surface it offers is its own outside, worked out from its shape and from
 * nothing else. Under a spot, the surface is where the way down from there first meets the ball or the egg it is,
 * and it faces there as the shape does; so its answers at two spots however near each other differ by just as
 * much as the shape does between them. A mover meets each spot of it as a slope, or as level where it is level
 * there; that it curves is told by asking again a little further on.
 *
 * <p>A mound is a round thing fixed in place with most of it under the ground: what stands above the ground is a
 * dome, and this is its surface. A boulder is one with less of it sunk. Nothing is built for either: they are
 * round things, and this is what any round thing offers.
 *
 * @param name  what the round thing is called
 * @param round its shape
 * @param facts what its surface is made of and what state it is in
 */
public record Rounded(String name, Ellipsoid round, Facts facts) implements Provider {

    /** How far over the surface a spot may be and still count as on it, in centimetres. */
    private static final double OVER = 2;

    /** How far from square to down it may face and count as level, in degrees. */
    private static final double LEVEL = 0.5;

    @Override
    public Optional<Patch> under(final Spot spot, final Spot down, final double reach) {
        // in half-widths the shape is a ball of one: where the way down first comes within one of the middle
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
        final Spot faces = new Spot(4 * at.across() / (round.across() * round.across()),
                4 * at.up() / (round.up() * round.up()), 4 * at.along() / (round.along() * round.along())).unit();
        final double upright = -faces.dot(down);
        if (upright <= 0) {
            return Optional.empty();
        }
        final double steep = Math.toDegrees(Math.acos(Math.min(1, upright)));
        // it goes on, seen from above, as far as its outline is from the spot: its outline being where it turns under
        final Spot level = at.minus(down.times(at.dot(down)));
        final double out = level.length() < 1e-9 ? round.out(faces.minus(down.times(faces.dot(down))).length() < 1e-9
                ? new Spot(1, 0, 0) : faces.minus(down.times(faces.dot(down))).unit()) : round.out(level.unit());
        return Optional.of(new Patch(name, at, faces, down, steep < LEVEL ? new Surfaces.Level() : new Surfaces.Slope(),
                facts.material(name, at), facts.condition(name, at), Math.max(0, out - level.length()), below));
    }

    /** A spot or a way in the shape's own frame, measured in its half-widths. */
    private Spot shrunk(final Spot in) {
        return new Spot(2 * in.across() / round.across(), 2 * in.up() / round.up(), 2 * in.along() / round.along());
    }
}
