package melons.innocent.road.tiles;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a sign has room to stand: beside a road on the ground or over it, not one dug into it; its posts, and the
 * ground under either end of its board, on no road's ground between how low its posts go and its top, nor any
 * junction's.
 *
 * @param roads where the roads are
 */
record Standing(Roads roads) {

    /** How far round a place its roads are looked for, in centimetres. */
    private static final double ROUND = 3_000;
    /** How far under how low a sign's posts go a road may pass and not be in its way. */
    private static final double UNDER = 100;
    /** How far down a road is dug that is too deep for a sign beside it. */
    private static final double DUG = 100;

    boolean clear(final Sign sign) {
        if (sign.up() < -DUG) {
            return false;
        }
        final List<double[]> feet = new ArrayList<>(sign.posts());
        feet.addAll(sign.ends());
        return feet.stream().allMatch(at -> clear(sign, at[0], at[1]));
    }

    private boolean clear(final Sign sign, final double x, final double z) {
        for (final Stretch stretch : roads.near(x, z, ROUND)) {
            final Piece.Spot spot = roads.piece(stretch).spot(x, z);
            if (spot != null && spot.within() >= -Piece.LIP && spot.up() > sign.low() - UNDER
                    && spot.up() < sign.top()) {
                return false;
            }
        }
        return roads.plates(x, z, 0).stream().allMatch(plate -> Double.isNaN(plate.top(x, z)));
    }
}
