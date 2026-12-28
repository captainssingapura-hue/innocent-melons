package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * What covers a tile's surface, piece by piece: the one rule, for whoever draws the pieces and for whoever says what is
 * stood on, so that what is seen and what is said are one.
 *
 * @param faced which way the surface faces
 * @param level how high the tile's own frame stands in the land
 */
record Covering(Leaning faced, double level) {

    private double mean(final List<Spot> corners) {
        return corners.stream().mapToDouble(Spot::up).average().orElseThrow();
    }

    /** The four corners of a cell of the surface, in order round it. */
    List<Spot> corners(final int column, final int row) {
        final Surface top = faced.top();
        return List.of(top.point(column, row), top.point(column + 1, row), top.point(column + 1, row + 1), top.point(
                column, row + 1));
    }

    /** Which way the ground faces at each of {@code corners}, with nothing dug in it. */
    List<Spot> facings(final List<Spot> corners) {
        return corners.stream().map(corner -> faced.leaning(corner.across(), corner.along())).toList();
    }

    /** Which way a piece of a cell faces at each of its corners: as what is dug there does, or as the ground. */
    List<Spot> facings(final Cell.Part piece) {
        return piece.dug().map(plane -> piece.corners().stream().map(corner -> plane.facing()).toList()).orElseGet(
                () -> facings(piece.corners()));
    }

    /** What covers a cell with such {@code corners}, facing so at each. */
    Ground cell(final List<Spot> corners, final List<Spot> facings) {
        return faced.covered(corners, level + mean(corners), faced.upward(corners, facings));
    }

    /** What covers a piece of a cell that something is dug in: what is left of the ground, as {@code cell} is. */
    Ground piece(final Cell.Part piece, final List<Spot> facings, final Ground cell) {
        return piece.dug().isEmpty() ? cell : faced.covered(piece.corners(), level + mean(piece.corners()), facings
                .stream().mapToDouble(Spot::up).min().orElseThrow());
    }
}
