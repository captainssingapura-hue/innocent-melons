package melons.innocent.grounds.stated;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;

import java.util.List;

/**
 * A piece of a sheet of ice as a solid: level, bulging everywhere seen from over it, and going down so far. Whoever is
 * in it is brought out by its top or its bottom and never by a side, since at each side the next piece goes on.
 *
 * @param corners its corners in order round it, all at the height of its top
 * @param down    how far it goes down, in centimetres
 */
record Floe(List<Spot> corners, double down) implements Form {

    Floe {
        corners = List.copyOf(corners);
    }

    @Override
    public boolean bulges() {
        return true;
    }

    @Override
    public Off off(final Spot spot) {
        final double top = corners.getFirst().up();
        final double over = spot.up() - top;
        final double under = top - down - spot.up();
        final Spot aside = aside(spot);
        final boolean above = over >= under;
        final double past = Math.max(over, under);
        final Spot upright = new Spot(0, above ? 1 : -1, 0);
        final double far = aside.length();
        if (far == 0) {
            return new Off(past, upright);
        }
        final Spot out = aside.plus(upright.times(Math.max(0, past)));
        return new Off(out.length(), out.unit());
    }

    /** The way on the level from the nearest of it to {@code spot}; no way at all, over it or under it. */
    private Spot aside(final Spot spot) {
        final Spot at = new Spot(spot.across(), 0, spot.along());
        boolean left = true;
        boolean right = true;
        Spot best = new Spot(0, 0, 0);
        double least = Double.POSITIVE_INFINITY;
        for (int corner = 0; corner < corners.size(); corner++) {
            final Spot from = level(corners.get(corner));
            final Spot along = level(corners.get((corner + 1) % corners.size())).minus(from);
            final Spot to = at.minus(from);
            final double side = along.across() * to.along() - along.along() * to.across();
            left &= side >= 0;
            right &= side <= 0;
            final double length = along.dot(along);
            final Spot way = to.minus(along.times(length > 0 ? Math.clamp(to.dot(along) / length, 0, 1) : 0));
            if (way.length() < least) {
                least = way.length();
                best = way;
            }
        }
        return left || right ? new Spot(0, 0, 0) : best;
    }

    private Spot level(final Spot corner) {
        return new Spot(corner.across(), 0, corner.along());
    }

    /** The box round it. */
    Bounds bounds() {
        final Bounds top = corners.stream().map(one -> new Bounds(one, one)).reduce(Bounds::and).orElseThrow();
        return new Bounds(top.least().minus(new Spot(0, down, 0)), top.most());
    }

    /** Whether {@code spot} is straight over it or under it. */
    boolean holds(final Spot spot) {
        return aside(spot).length() == 0;
    }
}
