package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.CarrierType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What faces a piece of road from across the ground beside it: the other way of the same road, where it lies beside it
 * on earth of its own and as good as level, with nothing between the two. Asked row after row by
 * the one thread that makes the piece, and it keeps what it has made of the others.
 */
final class Facing {

    /** How far apart two ways face each other, at most: further, what is between them is land. */
    static final double FAR = 3_000;
    /** How far apart it is felt for, and how often that is halved to find the edge. */
    private static final double FELT = 50;
    private static final int HALVED = 9;
    /** How much higher a road is that only passes over. */
    private static final double OVER = 300;

    /**
     * What faces a row.
     *
     * @param gap how wide the ground between them is, from barrier to barrier
     * @param up  how high the other is
     * @param by  its piece
     * @param s   how far along it that is, within a length from one of its rows to the next
     */
    record Across(double gap, double up, Piece by, double s) implements Scalar {
    }

    private final Roads roads;
    private final boolean right;
    private final List<Piece> around;
    private final Map<Stretch, Shared> shared = new HashMap<>();

    /** What faces {@code piece} of {@code roads} on its right, or else its left: the side towards the other way. */
    Facing(final Roads roads, final Piece piece, final boolean right) {
        this.roads = roads;
        this.right = right;
        final List<Piece> near = new Near(roads, piece.stretch().box()).to(piece.stretch().road());
        // where none of them goes the other way there is nothing to look for
        this.around = near.stream().anyMatch(other -> piece.rows().stream().anyMatch(other::against)) ? near
                : List.of();
    }

    /** On which side it is. */
    boolean right() {
        return right;
    }

    /** What may face anything in a box. */
    private record Near(Roads roads, Stretch.Box box) {

        List<Piece> to(final String road) {
            final Stretch.Box wider = new Stretch.Box(box.x0() - FAR, box.z0() - FAR, box.x1() + FAR, box.z1() + FAR);
            return roads.near((box.x0() + box.x1()) / 2, (box.z0() + box.z1()) / 2, Roads.LONG + FAR).stream()
                    .filter(other -> !other.road().equals(road) && other.box().over(wider)).map(roads::piece).toList();
        }
    }

    /** What faces {@code row}, if anything does. */
    Optional<Across> of(final Row row) {
        for (double gap = 0; gap <= FAR; gap += FELT) {
            for (final Piece other : around) {
                if (on(row, gap, other) != null) {
                    return other.against(row) ? met(row, gap, other) : Optional.empty();
                }
            }
        }
        return Optional.empty();
    }

    private Optional<Across> met(final Row row, final double within, final Piece other) {
        double off = Math.max(0, within - FELT);
        double on = within;
        for (int k = 0; k < HALVED && on > off; k++) {
            final double middle = (off + on) / 2;
            if (on(row, middle, other) == null) {
                off = middle;
            } else {
                on = middle;
            }
        }
        final Piece.Spot spot = on(row, on, other);
        // steeper than a bank, it is two banks, and each road's own
        if (Math.abs(spot.up() - row.up()) * Piece.BANK > on
                || shared.computeIfAbsent(other.stretch(), roads::shared).on(spot.length()) != CarrierType.EARTH) {
            return Optional.empty();
        }
        final double s = (other.rows().get(spot.length() - 1).s() + other.rows().get(spot.length()).s()) / 2;
        return Optional.of(new Across(on, spot.up(), other, s));
    }

    /** The spot on {@code other}, its barrier with it, so far out from a row's own; null, if it is not there. */
    private Piece.Spot on(final Row row, final double gap, final Piece other) {
        final double u = right ? row.edge() + Piece.LIP + gap : row.left() - Piece.LIP - gap;
        final Piece.Spot spot = other.spot(row.x(u), row.z(u));
        return spot == null || spot.within() < -Piece.LIP || spot.up() > row.up() + OVER
                || other.roofed(spot.length()) ? null : spot;
    }
}
