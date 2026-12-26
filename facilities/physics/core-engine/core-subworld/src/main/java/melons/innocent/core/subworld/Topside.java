package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;

import java.util.Optional;

/**
 * What there is to stand on of a thing, worked out from the thing itself and said by nobody: over a spot, the top
 * of the highest of its pieces at or under a height. So whatever bars a walker also bears one: a parapet's top, a
 * wall's, a stair's tread, a floor's slab, one over another as they are.
 *
 * @param provider what provides it
 * @param world    what kind of sub-world its provider belongs to
 * @param pieces   the thing's pieces
 * @param grip     how well it grips, of one
 */
public record Topside(String provider, Leaf<?> world, Pieces pieces, double grip) implements Walkable {

    /** How high and how far down the highest of all is looked for, where no height is said. */
    private static final double ANYWHERE = 1e9;

    @Override
    public Optional<Footing> at(final double across, final double along) {
        return under(across, along, ANYWHERE, 2 * ANYWHERE);
    }

    @Override
    public Optional<Footing> under(final double across, final double along, final double from, final double reach) {
        return pieces.top(across, along, from, reach).map(high -> new Footing(high, grip));
    }
}
