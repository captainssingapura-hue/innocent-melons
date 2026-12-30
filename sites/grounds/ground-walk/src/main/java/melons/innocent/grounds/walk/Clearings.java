package melons.innocent.grounds.walk;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.growing.Grounds;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where a land's woods may not be drawn as high as their trees from far off, for the groundworks there. A land far off
 * is flat from point to point of its shape, and those are further apart than a road is wide: a road through a wood
 * would lie under the treetops of the points beside it. So a point is no higher over the ground than a tree may be
 * anywhere in the pieces of the shape that meet in it, and what the pieces are over is seen.
 */
final class Clearings {

    /** How many spots of a square of the groundworks' map are asked each way what room they leave. */
    private static final int SPOTS = 2;

    /** A piece of the shape between four of its points, by its column and row. */
    private record Piece(long column, long row) {
    }

    private final Relief land;
    private final Grounds grounds;
    /** How high a tree may be in each piece that a groundwork has ground in, by how far apart the points are. */
    private final Map<Double, Map<Piece, Double>> least = new ConcurrentHashMap<>();

    /** Those of a land as nature left it, whose ground is as {@code grounds} says. */
    Clearings(final Relief land, final Grounds grounds) {
        this.land = land;
        this.grounds = grounds;
    }

    /**
     * How high over the ground a wood may be drawn at a spot, by a shape whose points are {@code apart}: at one of its
     * points, no higher than any of the four pieces about it leaves room for.
     */
    double room(final double across, final double along, final double apart) {
        final Map<Piece, Double> pieces = least.computeIfAbsent(apart, this::pieces);
        if (pieces.isEmpty()) {
            return Double.POSITIVE_INFINITY;
        }
        final double by = apart / 4;
        double room = Double.POSITIVE_INFINITY;
        for (int corner = 0; corner < 4; corner++) {
            room = Math.min(room, pieces.getOrDefault(piece(across + (corner % 2 == 0 ? -by : by), along + (corner < 2
                    ? -by : by), apart), Double.POSITIVE_INFINITY));
        }
        return room;
    }

    private Piece piece(final double across, final double along, final double apart) {
        return new Piece((long) Math.floor((across + land.side() / 2) / apart), (long) Math.floor((along + land.deep()
                / 2) / apart));
    }

    private Map<Piece, Double> pieces(final double apart) {
        final Map<Piece, Double> pieces = new HashMap<>();
        for (final Bounds square : grounds.squares()) {
            final double size = (square.most().across() - square.least().across()) / SPOTS;
            for (int spot = 0; spot < SPOTS * SPOTS; spot++) {
                final Spot at = square.least().plus(new Spot((spot % SPOTS + 0.5) * size, 0, (spot / SPOTS + 0.5)
                        * size));
                final double room = grounds.room(at.across(), at.along(), land.natural(at.across(), at.along()));
                if (room < Double.POSITIVE_INFINITY) {
                    pieces.merge(piece(at.across(), at.along(), apart), room, Math::min);
                }
            }
        }
        return pieces;
    }
}
