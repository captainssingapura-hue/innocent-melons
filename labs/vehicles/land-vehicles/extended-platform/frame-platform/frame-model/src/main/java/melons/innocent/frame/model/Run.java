package melons.innocent.frame.model;

import java.util.function.DoubleFunction;

/**
 * How a rail's four sides run along it, in its own frame: from {@code first} back to {@code last}.
 *
 * @param sides where they are at each place along
 * @param first its front end
 * @param last  its back end
 */
public record Run(DoubleFunction<Section> sides, double first, double last) {

    /** How far each side of a place its steepness is taken over. */
    private static final double STEP = 0.01;

    public Section at(final double along) {
        return sides.apply(along);
    }

    /** How steeply each side runs at {@code along}. */
    public Section steep(final double along) {
        final double ahead = Math.min(first, along + STEP);
        final double behind = Math.max(last, along - STEP);
        return at(ahead).less(at(behind), ahead - behind);
    }

    /** How much of a cut straight across a sheet {@code thick} thick takes up where it runs {@code steep}. */
    double through(final double thick, final double steep) {
        return thick * Math.hypot(1, steep);
    }

    /** What is just inside sheet {@code thick} thick on its top and its bottom: as wide, and lower by both. */
    public Run within(final double thick) {
        return new Run(along -> {
            final Section here = at(along);
            final Section steep = steep(along);
            return new Section(here.inner(), here.outer(), here.bottom() + through(thick, steep.bottom()),
                    here.top() - through(thick, steep.top()));
        }, first, last);
    }
}
