package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * Which way a tile's surface faces at a spot of it, in its own frame: as the land's heights say, where they know it
 * of themselves, so that every tile and every block, however coarse, faces alike where they meet; else reckoned from
 * the surface's points round the spot, as it always was. Where something is dug, it faces as what is dug does.
 *
 * @param land   the land the tile is of
 * @param origin where the tile's own frame stands in the land
 * @param top    the tile's surface
 */
record Leaning(Relief land, Spot origin, Surface top) {

    /** Which way the surface faces there with nothing dug in it. */
    Spot leaning(final double across, final double along) {
        return land.faces(origin.across() + across, origin.along() + along).orElseGet(() -> top.leaning(across,
                along));
    }

    /**
     * How much upward a patch of the surface with {@code corners} and {@code facings} is taken to face, for what
     * covers it: the least of its corners, as it always was; or, where the heights know which way they face, as they
     * face at the patch's middle, so that the same rule is asked at the same spot of the land however coarsely a patch
     * is had, and a finer patch is told only what the land is like nearer.
     */
    double upward(final List<Spot> corners, final List<Spot> facings) {
        final double across = corners.stream().mapToDouble(Spot::across).average().orElseThrow();
        final double along = corners.stream().mapToDouble(Spot::along).average().orElseThrow();
        return land.faces(origin.across() + across, origin.along() + along).map(Spot::up).orElseGet(() -> facings
                .stream().mapToDouble(Spot::up).min().orElseThrow());
    }

    /** What covers a patch of the surface with {@code corners}, so high and facing so much upward: at its middle. */
    Ground covered(final List<Spot> corners, final double high, final double upward) {
        return land.cover(origin.across() + corners.stream().mapToDouble(Spot::across).average().orElseThrow(), origin
                .along() + corners.stream().mapToDouble(Spot::along).average().orElseThrow(), high, upward);
    }

    /** Which way it faces there, as whatever is dug there does where that is lower. */
    Spot facing(final double across, final double along) {
        return land.faces(origin.across() + across, origin.along() + along).isPresent() && top.high(across, along)
                >= top.bare(across, along) ? leaning(across, along) : top.facing(across, along);
    }
}
