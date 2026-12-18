package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Side;

import java.util.List;
import java.util.Optional;

/**
 * The lines painted on a piece of road: unbroken along its outermost lanes' edges, broken between its lanes. Where
 * another road runs beside it in one carriageway, the line between the two is broken along the road gone on along, and
 * the one that leaves or joins has none there. They are counted from the side the road has its own line on, as lanes
 * are added and taken away on the other.
 *
 * @param roads the roads it is of
 * @param piece it
 */
record Painted(Roads roads, Piece piece) implements Scalar {

    /** How wide a line is; how far it lies over the road; how long a dash is, and from one to the next. */
    private static final double WIDE = 15;
    private static final double OVER = 0.6;
    private static final double DASH = 300;
    private static final double EVERY = 1_200;

    void on(final Sheet sheet, final Key tile) {
        for (int k = 1; k < piece.rows().size(); k++) {
            final Row one = piece.rows().get(k - 1);
            final Row other = piece.rows().get(k);
            final int lines = Math.min(one.lines().size(), other.lines().size());
            final boolean same = one.lines().size() == other.lines().size();
            for (int line = 0; line < lines; line++) {
                final boolean edge = line == 0 || line == lines - 1 && same;
                if (edge && unbroken(one.s(), side(line == 0))) {
                    laid(sheet, tile, one, other, line);
                }
            }
        }
        dashes(sheet, tile);
    }

    /** Its dashes, each where it would be whatever piece it is on: those that begin on this one. */
    private void dashes(final Sheet sheet, final Key tile) {
        final double from = piece.stretch().from();
        final double to = piece.stretch().to();
        for (double s = Math.ceil(from / EVERY) * EVERY; s < to; s += EVERY) {
            final Row one = roads.row(piece.stretch().road(), s);
            final Row other = roads.row(piece.stretch().road(), Math.min(s + DASH, roads.layout().lines()
                    .get(piece.stretch().road()).road().length()));
            final List<Double> lines = one.lines();
            if (lines.size() != other.lines().size() || other.s() - one.s() < 1) {
                continue;
            }
            for (int line = 0; line < lines.size(); line++) {
                final boolean edge = line == 0 || line == lines.size() - 1;
                if (!edge || broken(s, side(line == 0))) {
                    laid(sheet, tile, one, other, line);
                }
            }
        }
    }

    /** The side the first line is on, or else the last. */
    private Side side(final boolean first) {
        final Side lined = lined();
        return first ? lined : lined == Side.RIGHT ? Side.LEFT : Side.RIGHT;
    }

    private Side lined() {
        return roads.layout().lines().get(piece.stretch().road()).road().road().strips().lined();
    }

    private boolean unbroken(final double s, final Side side) {
        return beside(s, side).isEmpty();
    }

    private boolean broken(final double s, final Side side) {
        return beside(s, side).filter(run -> !run.branch()).isPresent();
    }

    private Optional<Beside.Run> beside(final double s, final Side side) {
        return roads.beside().at(piece.stretch().road(), s, side);
    }

    private void laid(final Sheet sheet, final Key tile, final Row one, final Row other, final int line) {
        final double a = across(one, line);
        final double b = across(other, line);
        sheet.face(point(tile, one, a - WIDE / 2), point(tile, one, a + WIDE / 2), point(tile, other, b + WIDE / 2),
                point(tile, other, b - WIDE / 2), new Sheet.Point(0, 1, 0));
    }

    /** Where across a row its {@code line}th line is. */
    private double across(final Row row, final int line) {
        return row.lines().get(lined() == Side.RIGHT ? line : row.lines().size() - 1 - line);
    }

    private Sheet.Point point(final Key tile, final Row row, final double u) {
        return new Sheet.Point(row.x(u) - tile.x(), row.up() + OVER, row.z(u) - tile.z());
    }
}
