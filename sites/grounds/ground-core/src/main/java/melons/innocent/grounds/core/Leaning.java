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

    /** How near its edge a spot of the surface is on it, in centimetres. */
    private static final double NEAR = 0.01;

    /** Which way the surface faces there with nothing dug in it. */
    Spot leaning(final double across, final double along) {
        return land.faces(origin.across() + across, origin.along() + along).orElseGet(() -> onTheEdge(across, along)
                ? beyond(across, along) : top.leaning(across, along));
    }

    /** Whether it is where the surface ends, on land whose heights are had from elsewhere and go on beyond it. */
    private boolean onTheEdge(final double across, final double along) {
        final Lattice points = top.lattice();
        final double x = across - points.across();
        final double z = along - points.along();
        return land.heights().isPresent() && (Math.min(x, z) < NEAR || x > (points.columns() - 1) * points.wide() - NEAR
                || z > (points.rows() - 1) * points.deep() - NEAR);
    }

    /**
     * Which way it faces there by how high the land is a point further to every side, as the surface has it of its own
     * points anywhere within it: so the next tile, whose edge it is too, has it facing the same.
     */
    private Spot beyond(final double across, final double along) {
        final double x = origin.across() + across;
        final double z = origin.along() + along;
        final double wide = top.lattice().wide();
        final double deep = top.lattice().deep();
        return new Spot((land.natural(x - wide, z) - land.natural(x + wide, z)) / (2 * wide), 1, (land.natural(x, z
                - deep) - land.natural(x, z + deep)) / (2 * deep)).unit();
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
