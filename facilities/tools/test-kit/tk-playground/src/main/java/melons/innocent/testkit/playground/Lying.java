package melons.innocent.testkit.playground;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Walkable;

import java.util.Optional;

/**
 * The top of a solid laid along a line as what there is to walk on of it, had from the solid's own answer: as high and
 * facing as its line's climb has it there, and of a line that passes over itself the pass under the height asked from.
 *
 * @param provider what provides it
 * @param world    what kind of sub-world that is
 * @param laid     the solid
 */
record Lying(String provider, Leaf<?> world, Laid laid) implements Walkable {

    /** How high the highest of all is looked for from, where no height is said. */
    private static final double ANYWHERE = 1e6;

    @Override
    public Optional<Footing> at(final double across, final double along) {
        return under(across, along, ANYWHERE, 2 * ANYWHERE);
    }

    @Override
    public Optional<Footing> under(final double across, final double along, final double from, final double reach) {
        return laid.under(new Spot(across, from, along), new Spot(0, -1, 0), reach)
                .map(topped -> new Footing(topped.at().up(), 1, topped.faces()));
    }
}
