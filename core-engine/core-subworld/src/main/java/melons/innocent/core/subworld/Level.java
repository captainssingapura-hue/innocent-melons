package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;

import java.util.Optional;

/**
 * A level surface without end: the ground of a flat place. It is smooth, having no step anywhere.
 *
 * @param provider what provides it
 * @param world    what kind of sub-world its provider belongs to
 * @param high     how high it is, in centimetres
 * @param grip     how well it grips, of one
 */
public record Level(String provider, Leaf<?> world, double high, double grip) implements Smooth {

    @Override
    public Optional<Footing> at(final double across, final double along) {
        return Optional.of(new Footing(high, grip));
    }
}
