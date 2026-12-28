package melons.innocent.core.faces;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;

/**
 * A flat four-cornered face, for whoever asks how near a spot is to it: its corners in order round it, and which way it
 * faces. It is taken as the two triangles it is drawn as.
 */
record Side(List<Spot> corners, Spot faces) {

    /** A triangle that takes up less than this, in square centimetres, is no face. */
    private static final double NOTHING = 1e-6;

    /**
     * Where a spot is from it.
     *
     * @param far    how far from the nearest of it, straight
     * @param over   how much further out than the spot it lies, the way it faces; less than nothing, further in
     * @param beside how far beside it the spot is, along it
     * @param faces  which way it faces
     */
    record Off(double far, double over, double beside, Spot faces) {
    }

    /** A patch, which faces as its corners do between them. */
    Side(final Patch patch) {
        this(patch.corners(), patch.facings().stream().reduce(Spot::plus).orElseThrow().unit());
    }

    /** Where {@code spot} is from it; nothing, where it takes up nothing. */
    Optional<Off> off(final Spot spot) {
        final Optional<Off> one = off(corners.get(0), corners.get(1), corners.get(2), spot);
        final Optional<Off> other = off(corners.get(0), corners.get(2), corners.get(3), spot);
        return other.filter(off -> one.isEmpty() || off.far() < one.get().far()).or(() -> one);
    }

    /**
     * Where a spot is from a triangle of it, reckoned square to the triangle itself: which way it is said to face is
     * for the light, and on a bend or a slope that is not quite square to it.
     */
    private Optional<Off> off(final Spot a, final Spot b, final Spot c, final Spot spot) {
        final Spot square = b.minus(a).cross(c.minus(a));
        if (square.length() < NOTHING) {
            return Optional.empty();
        }
        final Spot out = square.times(square.dot(faces) < 0 ? -1 : 1).unit();
        final Spot to = nearest(a, b, c, square.unit(), spot).minus(spot);
        final double over = to.dot(out);
        return Optional.of(new Off(to.length(), over, to.minus(out.times(over)).length(), faces));
    }

    /** The nearest of a triangle to a spot, {@code out} being square to it. */
    private Spot nearest(final Spot a, final Spot b, final Spot c, final Spot out, final Spot spot) {
        final Spot on = spot.minus(out.times(spot.minus(a).dot(out)));
        final List<Spot> round = List.of(a, b, c, a);
        Spot nearest = on;
        double least = Double.POSITIVE_INFINITY;
        boolean within = true;
        for (int side = 0; side < 3; side++) {
            final Spot from = round.get(side);
            final Spot way = round.get(side + 1).minus(from);
            if (way.cross(on.minus(from)).dot(out) < 0) {
                within = false;
                final Spot at = from.plus(way.times(Math.clamp(on.minus(from).dot(way) / way.dot(way), 0, 1)));
                if (at.minus(spot).length() < least) {
                    least = at.minus(spot).length();
                    nearest = at;
                }
            }
        }
        return within ? on : nearest;
    }
}
