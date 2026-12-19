package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.CarrierType;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * A piece of road with those it shares ground with, so that each spot of that ground has one surface; and what carries
 * it, which is a matter of what is beneath. A spot belongs to whichever road it lies further within. Where two are as
 * good as level, as where a slip road leaves, the surface goes over from the one's height to the other's as the edges
 * of each are left behind, so nothing that rolls from road to road meets a step; the less level they are the less it
 * does, till each keeps its own.
 *
 * @param piece   it
 * @param others  the pieces whose boxes meet its own
 * @param carried what carries each of its lengths from row to row
 */
public record Shared(Piece piece, List<Piece> others, List<CarrierType> carried) implements Scalar {

    /** How far apart two surfaces are, up and down, where neither heeds the other's height, in centimetres. */
    private static final double LEVEL = 40;
    /** And where the one passes over the other. */
    private static final double OVER = 300;
    /** How much further within one road than another a spot may be, and be as far within both, to look at. */
    private static final double HAIR = 1;
    /** How high a tunnel is inside, and how thick its roof is. */
    public static final double INSIDE = 500;
    static final double ROOF = 80;
    /** How far apart room for a bank is looked for. */
    private static final double FELT = 50;
    /** How far apart two roads dug into the ground are, at most, to be dug into it together. */
    private static final double APART = 1_500;

    public Shared {
        others = List.copyOf(others);
        carried = List.copyOf(carried);
    }

    Shared(final Piece piece, final List<Piece> others) {
        this(piece, others, IntStream.range(1, piece.rows().size()).mapToObj(k -> new Lying(piece, others).on(k))
                .toList());
    }

    /** What is under a piece, for what carries it to be told. */
    private record Lying(Piece piece, List<Piece> others) {

        CarrierType on(final int k) {
            final Row one = piece.rows().get(k - 1);
            final Row other = piece.rows().get(k);
            if (piece.roofed(k)) {
                return CarrierType.TUNNEL;
            } else if (Math.min(one.up(), other.up()) > Piece.DECKED || over(one) || over(other)) {
                return CarrierType.DECK;
            }
            return piece.open(k) ? CarrierType.TRENCH : CarrierType.EARTH;
        }

        /** Whether another road runs beneath one of its rows, not in a tunnel. */
        private boolean over(final Row row) {
            for (final double u : new double[] {row.left(), (row.left() + row.edge()) / 2, row.edge()}) {
                for (final Piece other : others) {
                    final Piece.Spot spot = other.spot(row.x(u), row.z(u));
                    if (spot != null && spot.up() < row.up() - OVER && !other.roofed(spot.length())) {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    /** What carries its {@code k}th length, from 1. */
    CarrierType on(final int k) {
        return carried.get(k - 1);
    }

    /** How high the surface is at a place of its own, on it, under its barrier or on its bank; or not a number. */
    public double top(final double x, final double z) {
        return mine(x, z) ? level(x, z) : Double.NaN;
    }

    /** Whether a place is its own: on it, under its barrier or on its bank, and further within it than any other. */
    boolean mine(final double x, final double z) {
        final Piece.Spot own = piece.spot(x, z);
        if (own == null || own.within() < -Piece.LIP && on(own.length()) != CarrierType.EARTH) {
            return false;
        }
        for (final Piece other : others) {
            final Piece.Spot spot = other.spot(x, z);
            if (heeds(own, other, spot) && (spot.within() > own.within() || spot.within() == own.within()
                    && senior(other))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Whether a place is its own, or as good as: no other is further within it by more than a hair. Where two roads lie
     * one on the other, as they part, whose a spot is is a matter of hairs; what is drawn of either may have them all.
     */
    boolean nearly(final double x, final double z) {
        final Piece.Spot own = piece.spot(x, z);
        if (own == null || own.within() < -Piece.LIP) {
            return false;
        }
        for (final Piece other : others) {
            final Piece.Spot spot = other.spot(x, z);
            if (heeds(own, other, spot) && spot.within() > own.within() + HAIR) {
                return false;
            }
        }
        return true;
    }

    /**
     * How high its surface is at a place on it or by it, whether or not it is its own: its own height, but where
     * another is as good as level with it, gone over towards that one's as far as the place is within that one. Not a
     * number, off it.
     */
    double level(final double x, final double z) {
        final Piece.Spot own = piece.spot(x, z);
        if (own == null) {
            return Double.NaN;
        }
        double sum = own.up() * Math.max(0, own.within());
        double weight = Math.max(0, own.within());
        for (final Piece other : others) {
            final Piece.Spot spot = other.spot(x, z);
            if (!heeds(own, other, spot)) {
                continue;
            }
            final double heeded = Math.max(0, 1 - Math.abs(spot.up() - own.up()) / LEVEL) * Math.max(0, spot.within());
            sum += spot.up() * heeded;
            weight += heeded;
        }
        return weight > 0 ? sum / weight : own.up();
    }

    /** Whether another's spot is of the same ground as its own: there, not over or under it, nor in a tunnel apart. */
    private boolean heeds(final Piece.Spot own, final Piece other, final Piece.Spot spot) {
        return spot != null && Math.abs(spot.up() - own.up()) <= OVER && other.roofed(spot.length()) == piece.roofed(
                own.length());
    }

    /** Which of two roads a spot as far within both belongs to: that does not matter, so long as it is one of them. */
    private boolean senior(final Piece other) {
        return other.stretch().road().compareTo(piece.stretch().road()) < 0;
    }

    /** How high its underside is there: its deck's or its floor's, or the ground. */
    public double underside(final double x, final double z) {
        final double top = top(x, z);
        final Piece.Spot own = piece.spot(x, z);
        return own != null && on(own.length()) == CarrierType.EARTH ? Math.min(top, 0) : top - Piece.DEEP;
    }

    /** Whether any of it is in a tunnel. */
    public boolean roofed() {
        return carried.contains(CarrierType.TUNNEL);
    }

    /** How high the ceiling of its tunnel is at a place; not a number, where it is in none. */
    public double ceiling(final double x, final double z) {
        final Piece.Spot own = piece.spot(x, z);
        return own == null || own.within() < -Piece.LIP || !piece.roofed(own.length()) ? Double.NaN
                : own.up() + INSIDE;
    }

    /**
     * How high the ground over its tunnel is at a place: level; or where another road is dug into that, under its
     * floor. Not a number, where it is in no tunnel.
     */
    public double cover(final double x, final double z) {
        final double ceiling = ceiling(x, z);
        double cover = Double.isNaN(ceiling) ? Double.NaN : 0;
        for (final Piece other : others) {
            final double dug = other.dug(x, z);
            cover = dug < cover && dug > ceiling ? dug : cover;
        }
        return cover;
    }

    /**
     * Another road beside it that is dug into the ground too, near enough for the ground between them to be dug away
     * with them: how far out from a row's edge that one's edge is, and how high that is there.
     *
     * @param out how far out, in centimetres
     * @param up  how high
     */
    record Sunk(double out, double up) implements Scalar {
    }

    /** Such a road beside a row, on its right or its left, if there is one. */
    Optional<Sunk> sunk(final Row row, final boolean right) {
        for (double out = 2 * Barrier.WIDE; out <= APART; out += FELT) {
            final double u = right ? row.edge() + out : row.left() - out;
            for (final Piece other : others) {
                final Piece.Spot spot = other.spot(row.x(u), row.z(u));
                if (spot != null && spot.within() >= -Piece.LIP && !Double.isNaN(other.dug(row.x(u), row.z(u)))
                        && Math.abs(spot.up() - row.up()) < OVER) {
                    return Optional.of(new Sunk(out, spot.up()));
                }
            }
        }
        return Optional.empty();
    }

    /** How far out the bank beside a row may run before another road is in its way; all of it, if none is. */
    double room(final Row row, final boolean right) {
        final double run = piece.bank(row.up());
        for (double out = 0; out < run; out += FELT) {
            final double u = right ? row.edge() + Piece.LIP + out : row.left() - Piece.LIP - out;
            for (final Piece other : others) {
                final Piece.Spot spot = other.spot(row.x(u), row.z(u));
                if (spot != null && spot.within() >= -Piece.LIP && spot.up() < row.up() + OVER
                        && !other.roofed(spot.length())) {
                    return Math.max(0, out - FELT);
                }
            }
        }
        return run;
    }
}
