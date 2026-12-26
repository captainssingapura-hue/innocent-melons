package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;

import java.util.List;
import java.util.Optional;

/**
 * A floor as its slabs: level, as high as said, wherever one of its slabs lies under the spot, and not elsewhere.
 *
 * @param provider what provides it
 * @param world    what kind of sub-world its provider belongs to
 * @param high     how high it is, in centimetres
 * @param slabs    the boxes round its slabs, where they are
 * @param grip     how well it grips, of one
 */
public record Slabs(String provider, Leaf<?> world, double high, List<Bounds> slabs, double grip)
        implements Floored {

    public Slabs {
        slabs = List.copyOf(slabs);
    }

    @Override
    public Optional<Footing> at(final double across, final double along) {
        for (final Bounds slab : slabs) {
            if (slab.least().across() <= across && across <= slab.most().across()
                    && slab.least().along() <= along && along <= slab.most().along()) {
                return Optional.of(new Footing(high, grip));
            }
        }
        return Optional.empty();
    }
}
