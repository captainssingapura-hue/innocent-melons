package melons.innocent.grounds.kept;

import melons.innocent.grounds.leaves.Points;

/** How a grid of points is parted: by whole squares from the middle of its place. */
record PartedPoints(Points points, int side) {

    Parting parting() {
        return new Parting(from(points.west()), from(points.south()), points.columns(), points.rows(), side);
    }

    /** How many points from the middle a grid begins. */
    private int from(final double begins) {
        return (int) Math.clamp(Math.floor(begins / points.apart() + 0.5), Integer.MIN_VALUE, Integer.MAX_VALUE);
    }
}
