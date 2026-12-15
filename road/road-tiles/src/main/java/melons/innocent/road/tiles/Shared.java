package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A piece of road with those it shares ground with, so that each spot of that ground has one surface. A spot belongs to
 * whichever road it lies further within. Where two are as good as level, as where a slip road leaves, the surface goes
 * over from the one's height to the other's as the edges of each are left behind, so nothing that rolls from road to
 * road meets a step; the less level they are the less it does, till each keeps its own.
 *
 * @param piece  it
 * @param others the pieces whose boxes meet its own
 */
public record Shared(Piece piece, List<Piece> others) implements Scalar {

    /** How far apart two surfaces are, up and down, where neither heeds the other's height, in centimetres. */
    private static final double LEVEL = 40;
    /** And where the one passes over the other. */
    private static final double OVER = 300;

    public Shared {
        others = List.copyOf(others);
    }

    /**
     * How high the surface is at a place of its own on it, on its verge or under its parapet; not a number, anywhere
     * else.
     */
    public double top(final double x, final double z) {
        final Piece.Spot own = piece.spot(x, z);
        if (own == null) {
            return Double.NaN;
        }
        double sum = own.up() * Math.max(0, own.within());
        double weight = Math.max(0, own.within());
        for (final Piece other : others) {
            final Piece.Spot spot = other.spot(x, z);
            if (spot == null || Math.abs(spot.up() - own.up()) > OVER) {
                continue;
            }
            if (spot.within() > own.within() || spot.within() == own.within() && senior(other)) {
                return Double.NaN;
            }
            final double heeded = Math.max(0, 1 - Math.abs(spot.up() - own.up()) / LEVEL) * Math.max(0, spot.within());
            sum += spot.up() * heeded;
            weight += heeded;
        }
        return weight > 0 ? sum / weight : own.up();
    }

    /** Which of two roads a spot as far within both belongs to: that does not matter, so long as it is one of them. */
    private boolean senior(final Piece other) {
        return other.stretch().road().compareTo(piece.stretch().road()) < 0;
    }

    /** How high its underside is there: its deck's, or the ground. */
    public double underside(final double x, final double z) {
        final double top = top(x, z);
        return top > Piece.DECKED ? top - Piece.DEEP : Math.min(top, 0);
    }
}
