package melons.innocent.road.tiles;

/**
 * A tile of road to be drawn: its surface, its lines, and what carries it, each a sheet in the tile's own frame from
 * its near left corner, as high as the map. Made whole, and then only read.
 */
public final class Sheets {

    private final Key tile;
    private final Sheet surface = new Sheet();
    private final Sheet lines = new Sheet();
    private final Sheet carrying = new Sheet();

    /** {@code tile} of {@code roads}. */
    public Sheets(final Roads roads, final Key tile) {
        this.tile = tile;
        for (final Stretch stretch : roads.in(tile)) {
            final Piece piece = roads.piece(stretch);
            surfaced(piece);
            new Painted(roads, piece).on(lines, tile);
            new Carrying(roads, piece).on(carrying, tile);
            roads.parapets(roads.shared(stretch)).forEach(parapet -> parapet.on(carrying, tile));
        }
    }

    private void surfaced(final Piece piece) {
        for (int k = 1; k < piece.rows().size(); k++) {
            final Row one = piece.rows().get(k - 1);
            final Row other = piece.rows().get(k);
            final boolean low = Math.max(one.up(), other.up()) < Piece.LOW;
            final double lip = low ? 0 : Piece.LIP;
            surface.face(point(one, one.left() - lip), point(one, one.edge() + lip), point(other, other.edge() + lip),
                    point(other, other.left() - lip), new Sheet.Point(0, 1, 0));
            if (low) {
                verge(one, other, one.left(), other.left(), -Piece.VERGE);
                verge(one, other, one.edge(), other.edge(), Piece.VERGE);
            }
        }
    }

    /** The verge from a road's edge out and down to the ground. */
    private void verge(final Row one, final Row other, final double a, final double b, final double out) {
        surface.face(point(one, a), point(other, b), down(other, b + out), down(one, a + out),
                new Sheet.Point(0, 1, 0));
    }

    private Sheet.Point down(final Row row, final double u) {
        return new Sheet.Point(row.x(u) - tile.x(), 0, row.z(u) - tile.z());
    }

    private Sheet.Point point(final Row row, final double u) {
        return new Sheet.Point(row.x(u) - tile.x(), row.up(), row.z(u) - tile.z());
    }

    public Key tile() {
        return tile;
    }

    public Sheet surface() {
        return surface;
    }

    public Sheet lines() {
        return lines;
    }

    public Sheet carrying() {
        return carrying;
    }
}
