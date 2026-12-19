package melons.innocent.road.tiles;

/**
 * Draws lengths of road on a sheet, in a tile's own frame: what runs along it from one row to the next, as it is seen
 * cut across.
 *
 * @param sheet what is drawn on
 * @param tile  in whose frame
 */
record Drawing(Sheet sheet, Key tile) {

    /** A place on or beside a row: so far across from its line, and so high on the map. */
    Sheet.Point at(final Row row, final double u, final double up) {
        return new Sheet.Point(row.x(u) - tile.x(), up, row.z(u) - tile.z());
    }

    /** A place on the map, so far east, so high and so far north, in the tile's frame. */
    Sheet.Point at(final double east, final double high, final double north) {
        return new Sheet.Point(east - tile.x(), high, north - tile.z());
    }

    /** The same, {@code ahead} on from the row. */
    Sheet.Point at(final Row row, final double u, final double ahead, final double up) {
        return new Sheet.Point(row.x(u) - row.right().z() * ahead - tile.x(), up,
                row.z(u) + row.right().x() * ahead - tile.z());
    }

    /** The way across a row {@code out} to the right, {@code up} and {@code on} along the road. */
    Sheet.Point way(final Row row, final double out, final double up, final double on) {
        return new Sheet.Point(out * row.right().x() - on * row.right().z(), up, out * row.right().z()
                + on * row.right().x());
    }

    /**
     * A thing as long as {@code barrier} and beside it, cut across as {@code outline} says: each corner so far out and
     * so high over the road, going up its inner face, over it and down its outer one.
     */
    void along(final Barrier barrier, final double[][] outline) {
        final double way = barrier.right() ? 1 : -1;
        for (int k = 1; k < outline.length; k++) {
            final double[] a = outline[k - 1];
            final double[] b = outline[k];
            sheet.face(at(barrier, barrier.one(), a), at(barrier, barrier.other(), a), at(barrier, barrier.other(), b),
                    at(barrier, barrier.one(), b), way(barrier.one(), way * (a[1] - b[1]), b[0] - a[0], 0));
        }
    }

    /** One corner of an outline, at a row. */
    Sheet.Point at(final Barrier barrier, final Row row, final double[] corner) {
        return at(row, barrier.across(row, corner[0]), row.up() + corner[1]);
    }

    /** A wall straight up and down along the road, {@code a} across from the one row and {@code b} from the other. */
    void wall(final Row one, final double a, final double lowA, final double highA, final Row other, final double b,
              final double lowB, final double highB, final double way) {
        sheet.face(at(one, a, lowA), at(other, b, lowB), at(other, b, highB), at(one, a, highA), way(one, way, 0, 0));
    }

    /** A sheet across the road from row to row, level across, so high at each, facing up or down. */
    void level(final Row one, final double leftA, final double rightA, final double upA, final Row other,
               final double leftB, final double rightB, final double upB, final double facing) {
        sheet.face(at(one, leftA, upA), at(one, rightA, upA), at(other, rightB, upB), at(other, leftB, upB),
                new Sheet.Point(0, facing, 0));
    }

    /** A wall straight across the road at a row, from {@code low} to {@code high}, facing on along it or back. */
    void across(final Row row, final double left, final double right, final double low, final double high,
                final double on) {
        sheet.face(at(row, left, low), at(row, right, low), at(row, right, high), at(row, left, high),
                way(row, 0, 0, on));
    }
}
