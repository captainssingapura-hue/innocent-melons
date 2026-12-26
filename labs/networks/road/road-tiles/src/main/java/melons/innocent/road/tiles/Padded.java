package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Padding;

import java.util.List;

/**
 * A length of the ground between two ways, all of it, as it is laid: level from the edge of the one to the edge of the
 * other, over whatever banks they have there, in layers.
 *
 * @param one     the row of the one it begins at
 * @param from    what faces that
 * @param other   the row it ends at
 * @param to      what faces that
 * @param right   on which side of them
 * @param padding what is laid
 */
public record Padded(Row one, Facing.Across from, Row other, Facing.Across to, boolean right, Padding padding)
        implements Scalar {

    /** How far under the roads it lies, at either edge, and that it goes on under the other's. */
    private static final double SUNK = 3;
    private static final double UNDER = 5;
    /** Ground no higher than this ends at no wall to speak of. */
    private static final double LOW = 15;
    /** A hedge cut across: each corner so far over it and so high, as parts of how wide and how high it is. */
    private static final double[][] HEDGE = {{0.06, 0}, {0, 0.5}, {0.14, 0.88}, {0.36, 1}, {0.64, 1}, {0.86, 0.88},
        {1, 0.5}, {0.94, 0}};

    /** How much ground it covers, in square centimetres: as good as, where the two are not quite alongside. */
    public double area() {
        return (from.gap() + to.gap()) / 2 * (other.s() - one.s());
    }

    /** Whether it goes on from where {@code before} ends, laid the same. */
    boolean on(final Padded before) {
        return before.other.s() == one.s() && before.padding.equals(padding);
    }

    /** The place {@code on} of the way along it and {@code out} from the one road, on the map. */
    Sheet.Point place(final double on, final double out) {
        final double b = out * to.gap() / Math.max(1, from.gap() * (1 - on) + to.gap() * on);
        final double a = out * from.gap() / Math.max(1, from.gap() * (1 - on) + to.gap() * on);
        return new Sheet.Point(one.x(u(one, a)) * (1 - on) + other.x(u(other, b)) * on,
                up(one, from, a) * (1 - on) + up(other, to, b) * on,
                one.z(u(one, a)) * (1 - on) + other.z(u(other, b)) * on);
    }

    void on(final Drawing grass, final Drawing paved, final Drawing flowers) {
        final List<Double> a = padding.widths(from.gap());
        final List<Double> b = padding.widths(to.gap());
        double atA = 0;
        double atB = 0;
        for (int k = 0; k < padding.layers().size(); k++) {
            final Padding.Layer layer = padding.layers().get(k);
            final boolean last = k == padding.layers().size() - 1;
            laid(layer.cover() == Padding.Cover.PAVED ? paved : grass, atA, atA + a.get(k) + (last ? UNDER : 0), atB,
                    atB + b.get(k) + (last ? UNDER : 0));
            if (layer.cover() == Padding.Cover.FLOWERS) {
                hedge(flowers, layer.high(), new double[] {atA, a.get(k), atB, b.get(k)});
            }
            atA += a.get(k);
            atB += b.get(k);
        }
    }

    /** Its end, at the row it begins at or the one it ends at: where no more of the same goes on from it. */
    void ended(final boolean first, final Drawing concrete, final Drawing flowers) {
        final Row row = first ? one : other;
        final Facing.Across across = first ? from : to;
        final double on = first ? -1 : 1;
        if (Math.max(row.up(), across.up()) > LOW) {
            concrete.sheet().face(concrete.at(row, u(row, 0), 0), concrete.at(row, u(row, across.gap()), 0),
                    concrete.at(row, u(row, across.gap()), up(row, across, across.gap())),
                    concrete.at(row, u(row, 0), up(row, across, 0)), concrete.way(row, 0, 0, on));
        }
        double at = 0;
        for (int k = 0; k < padding.layers().size(); k++) {
            final double wide = padding.widths(across.gap()).get(k);
            final double high = padding.layers().get(k).high();
            if (padding.layers().get(k).cover() == Padding.Cover.FLOWERS) {
                for (int c = 0; c < HEDGE.length / 2 - 1; c++) {
                    final int[] face = {c, c + 1, HEDGE.length - 2 - c, HEDGE.length - 1 - c};
                    final Sheet.Point[] corners = new Sheet.Point[face.length];
                    for (int q = 0; q < face.length; q++) {
                        corners[q] = corner(flowers, row, across, at + HEDGE[face[q]][0] * wide, HEDGE[face[q]][1]
                                * high);
                    }
                    flowers.sheet().face(corners[0], corners[1], corners[2], corners[3], flowers.way(row, 0, 0, on));
                }
            }
            at += wide;
        }
    }

    private void laid(final Drawing cover, final double fromA, final double toA, final double fromB,
                      final double toB) {
        cover.sheet().face(corner(cover, one, from, fromA, 0), corner(cover, one, from, toA, 0),
                corner(cover, other, to, toB, 0), corner(cover, other, to, fromB, 0), new Sheet.Point(0, 1, 0));
    }

    private void hedge(final Drawing flowers, final double high, final double[] at) {
        final double way = right ? 1 : -1;
        for (int k = 1; k < HEDGE.length; k++) {
            final double[] a = HEDGE[k - 1];
            final double[] b = HEDGE[k];
            flowers.sheet().face(corner(flowers, one, from, at[0] + a[0] * at[1], a[1] * high),
                    corner(flowers, other, to, at[2] + a[0] * at[3], a[1] * high),
                    corner(flowers, other, to, at[2] + b[0] * at[3], b[1] * high),
                    corner(flowers, one, from, at[0] + b[0] * at[1], b[1] * high),
                    flowers.way(one, way * (a[1] - b[1]) * high, (b[0] - a[0]) * at[1], 0));
        }
    }

    private Sheet.Point corner(final Drawing drawing, final Row row, final Facing.Across across, final double out,
                               final double high) {
        return drawing.at(row, u(row, out), up(row, across, out) + high);
    }

    private double u(final Row row, final double out) {
        return right ? row.edge() + Piece.LIP + out : row.left() - Piece.LIP - out;
    }

    private double up(final Row row, final Facing.Across across, final double out) {
        final double on = across.gap() == 0 ? 0 : Math.min(1, out / across.gap());
        return row.up() + (across.up() - row.up()) * on - SUNK;
    }
}
