package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Which of the lakes something is known of is the one on a map: one about as large, whose water leaves it at the shore
 * the map has. A great one is told by its size alone, though its outlet is further off, as where a river it has filled
 * is taken for a part of it.
 */
final class Matching {

    /** One may be so many times as large as the other. */
    private static final double ALIKE = 2.2;
    /** The outlet is no more than so many kilometres off, and so much of how wide the lake is. */
    private static final double NEAR = 4;
    private static final double WIDE = 0.1;
    /** Those of more square kilometres than this, and this much alike, may have it so much of their width off. */
    private static final double GREAT = 300;
    private static final double SAME = 1.12;
    private static final double OFF = 0.4;
    private static final double DEGREE = Math.toRadians(1) * Spot.RADIUS_KM;

    private final Map<Integer, List<Known>> rows;

    /** Among these. */
    Matching(final List<Known> known) {
        rows = known.stream().collect(Collectors.groupingBy(one -> row(one.outlet().north())));
    }

    /** What is known of the lake that has those cells. */
    Optional<Known> of(final Patch drawn) {
        final double km = drawn.km();
        final double wide = Math.sqrt(km);
        final double reach = (NEAR + OFF * wide) / DEGREE;
        final double north = 90 - (double) drawn.north() / Patch.TO_A_DEGREE + reach;
        final double south = 90 - (double) (drawn.north() + drawn.rows()) / Patch.TO_A_DEGREE - reach;
        Known best = null;
        double least = Double.POSITIVE_INFINITY;
        for (int row = row(south); row <= row(north); row++) {
            for (final Known one : rows.getOrDefault(row, List.of())) {
                final double unlike = Math.abs(Math.log(one.km() / km));
                if (unlike < Math.log(ALIKE) && beside(drawn, one.outlet(), reach)) {
                    final double off = off(drawn, one.outlet());
                    final boolean its = off < NEAR + WIDE * wide || km > GREAT && unlike < Math.log(SAME) && off < OFF
                            * wide;
                    if (its && unlike + off / wide < least) {
                        least = unlike + off / wide;
                        best = one;
                    }
                }
            }
        }
        return Optional.ofNullable(best);
    }

    private int row(final double north) {
        return (int) Math.floor(north);
    }

    /** Whether a spot is no more than so many degrees of latitude west or east of a piece, or in it. */
    private boolean beside(final Patch drawn, final Spot spot, final double reach) {
        final double west = (double) drawn.west() / Patch.TO_A_DEGREE - 180;
        final double wide = (double) drawn.columns() / Patch.TO_A_DEGREE;
        final double more = reach / Math.max(0.05, Math.cos(Math.toRadians(spot.north())));
        return Math.abs(Math.IEEEremainder(spot.east() - west - wide / 2, 360)) < wide / 2 + more;
    }

    /** How many kilometres a spot is from the nearest of the cells. */
    private double off(final Patch drawn, final Spot spot) {
        final double across = Math.cos(Math.toRadians(spot.north()));
        return DEGREE * Math.sqrt(drawn.cells().stream().mapToDouble(cell -> {
            final Spot middle = drawn.middle(cell / drawn.columns(), cell % drawn.columns());
            final double down = middle.north() - spot.north();
            final double along = Math.IEEEremainder(middle.east() - spot.east(), 360) * across;
            return down * down + along * along;
        }).min().orElseThrow());
    }
}
