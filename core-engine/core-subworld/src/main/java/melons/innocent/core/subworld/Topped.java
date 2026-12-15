package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;

import java.util.List;
import java.util.Optional;

/**
 * The tops of a thing's pieces as a surface: over a spot, the highest top of any piece that lies under it; where no
 * piece does, the surface is not. So it ends at the thing's edges.
 *
 * @param provider what provides it
 * @param world    what kind of sub-world its provider belongs to
 * @param pieces   the boxes round the thing's pieces, where they are
 * @param grip     how well it grips, of one
 */
public record Topped(String provider, Leaf<?> world, List<Bounds> pieces, double grip) implements Walkable {

    public Topped {
        pieces = List.copyOf(pieces);
    }

    @Override
    public Optional<Footing> at(final double across, final double along) {
        double high = Double.NEGATIVE_INFINITY;
        for (final Bounds piece : pieces) {
            if (piece.least().across() <= across && across <= piece.most().across()
                    && piece.least().along() <= along && along <= piece.most().along()) {
                high = Math.max(high, piece.most().up());
            }
        }
        return high == Double.NEGATIVE_INFINITY ? Optional.empty() : Optional.of(new Footing(high, grip));
    }
}
